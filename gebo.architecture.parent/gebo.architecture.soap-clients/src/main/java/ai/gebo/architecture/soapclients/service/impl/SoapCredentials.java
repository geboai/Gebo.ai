/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.PEMEncryptedKeyPair;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.openssl.jcajce.JceOpenSSLPKCS8DecryptorProviderBuilder;
import org.bouncycastle.openssl.jcajce.JcePEMDecryptorProviderBuilder;
import org.bouncycastle.pkcs.PKCS8EncryptedPrivateKeyInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboX509CertificateContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import lombok.AllArgsConstructor;

/**
 * The X.509 certificates of the SOAP web services, read from their secrets: the
 * certificate, its chain and its private key, for the client certificate of mutual
 * TLS and for the WS-Security signature. What is read is kept while the secret is
 * the same.
 */
@Component
@AllArgsConstructor
class SoapCredentials {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapCredentials.class);
	private static final BouncyCastleProvider BOUNCY_CASTLE = new BouncyCastleProvider();

	/** A certificate, its chain after it, and its private key. */
	record Credential(PrivateKey key, X509Certificate[] chain) {
		X509Certificate certificate() {
			return chain[0];
		}
	}

	private record Kept(String fingerprint, Credential credential, SSLContext tls) {
	}

	private final IGeboSecretsAccessService secrets;
	private final Map<String, Kept> kept = new ConcurrentHashMap<>();

	/** The certificate of a secret. */
	Credential credential(String secretCode) throws Exception {
		return kept(secretCode).credential();
	}

	/** The TLS context that presents the certificate of a secret as client certificate. */
	SSLContext tls(String secretCode) throws Exception {
		return kept(secretCode).tls();
	}

	private Kept kept(String secretCode) throws Exception {
		final AbstractGeboSecretContent secret = secretCode != null ? secrets.getSecretContentById(secretCode) : null;
		if (secret == null) {
			throw new IllegalStateException("the certificate secret is not there any more");
		}
		if (secret.type() != GeboSecretType.X509_CERTIFICATE) {
			throw new IllegalStateException(
					"the secret is of the kind " + secret.type() + ", not an X.509 certificate");
		}
		final GeboX509CertificateContent content = (GeboX509CertificateContent) secret;
		final String fingerprint = fingerprint(content);
		final Kept known = kept.get(secretCode);
		if (known != null && known.fingerprint().equals(fingerprint)) {
			return known;
		}
		final Credential credential = read(content);
		final Kept read = new Kept(fingerprint, credential, tlsOf(credential));
		kept.put(secretCode, read);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The certificate of the secret " + secretCode + " is read: "
					+ credential.certificate().getSubjectX500Principal().getName() + ", valid until "
					+ credential.certificate().getNotAfter());
		}
		return read;
	}

	private static String fingerprint(GeboX509CertificateContent content) throws Exception {
		final MessageDigest digest = MessageDigest.getInstance("SHA-256");
		for (String part : new String[] { content.getCertificate(), content.getPrivateKey(), content.getPkcs12(),
				content.getPassword(), content.getAlias() }) {
			digest.update(String.valueOf(part).getBytes(StandardCharsets.UTF_8));
			digest.update((byte) 0);
		}
		return HexFormat.of().formatHex(digest.digest());
	}

	/**
	 * Reads the certificate of a secret, and checks that its private key is the one of
	 * the certificate.
	 *
	 * @throws IllegalArgumentException saying what is wrong in the secret
	 */
	static Credential read(GeboX509CertificateContent content) throws Exception {
		final char[] password = content.getPassword() != null ? content.getPassword().toCharArray() : new char[0];
		final Credential credential = notBlank(content.getPkcs12()) ? fromKeystore(content, password)
				: fromPem(content, password);
		check(credential);
		return credential;
	}

	private static Credential fromKeystore(GeboX509CertificateContent content, char[] password) throws Exception {
		final KeyStore keystore = KeyStore.getInstance("PKCS12");
		try {
			keystore.load(new ByteArrayInputStream(Base64.getMimeDecoder().decode(content.getPkcs12().trim())),
					password);
		} catch (Exception unreadable) {
			throw new IllegalArgumentException(
					"the PKCS#12 keystore cannot be opened: " + unreadable.getMessage() + " (is the password right?)",
					unreadable);
		}
		String alias = notBlank(content.getAlias()) ? content.getAlias().trim() : null;
		if (alias == null) {
			for (String candidate : Collections.list(keystore.aliases())) {
				if (keystore.isKeyEntry(candidate)) {
					alias = candidate;
					break;
				}
			}
		}
		if (alias == null || !keystore.isKeyEntry(alias)) {
			throw new IllegalArgumentException(alias == null ? "the PKCS#12 keystore has no private key"
					: "the PKCS#12 keystore has no private key called " + alias);
		}
		final PrivateKey key = (PrivateKey) keystore.getKey(alias, password);
		final Certificate[] chain = keystore.getCertificateChain(alias);
		if (chain == null || chain.length == 0) {
			throw new IllegalArgumentException("the PKCS#12 keystore has no certificate for its private key");
		}
		final X509Certificate[] certificates = new X509Certificate[chain.length];
		for (int i = 0; i < chain.length; i++) {
			certificates[i] = (X509Certificate) chain[i];
		}
		return new Credential(key, certificates);
	}

	private static Credential fromPem(GeboX509CertificateContent content, char[] password) throws Exception {
		if (!notBlank(content.getCertificate()) || !notBlank(content.getPrivateKey())) {
			throw new IllegalArgumentException(
					"give the certificate and its private key in PEM, or a PKCS#12 keystore");
		}
		final List<X509Certificate> chain = new ArrayList<>();
		try {
			for (Certificate certificate : CertificateFactory.getInstance("X.509").generateCertificates(
					new ByteArrayInputStream(content.getCertificate().trim().getBytes(StandardCharsets.US_ASCII)))) {
				chain.add((X509Certificate) certificate);
			}
		} catch (Exception unreadable) {
			throw new IllegalArgumentException("the certificate is not a PEM X.509 certificate", unreadable);
		}
		if (chain.isEmpty()) {
			throw new IllegalArgumentException("the certificate is not a PEM X.509 certificate");
		}
		return new Credential(privateKey(content.getPrivateKey(), password), chain.toArray(new X509Certificate[0]));
	}

	private static PrivateKey privateKey(String pem, char[] password) throws Exception {
		final Object read;
		try (PEMParser parser = new PEMParser(new StringReader(pem.trim()))) {
			read = parser.readObject();
		} catch (Exception unreadable) {
			throw new IllegalArgumentException("the private key is not a PEM private key", unreadable);
		}
		final JcaPEMKeyConverter converter = new JcaPEMKeyConverter();
		try {
			if (read instanceof PrivateKeyInfo info) {
				return converter.getPrivateKey(info);
			}
			if (read instanceof PEMKeyPair pair) {
				return converter.getKeyPair(pair).getPrivate();
			}
			if (read instanceof PKCS8EncryptedPrivateKeyInfo encrypted) {
				return converter.getPrivateKey(encrypted.decryptPrivateKeyInfo(
						new JceOpenSSLPKCS8DecryptorProviderBuilder().setProvider(BOUNCY_CASTLE).build(password)));
			}
			if (read instanceof PEMEncryptedKeyPair encrypted) {
				return converter.getKeyPair(
						encrypted.decryptKeyPair(new JcePEMDecryptorProviderBuilder().setProvider(BOUNCY_CASTLE)
								.build(password)))
						.getPrivate();
			}
		} catch (IllegalArgumentException wrong) {
			throw wrong;
		} catch (Exception undecipherable) {
			throw new IllegalArgumentException(
					"the private key cannot be opened: " + undecipherable.getMessage() + " (is the password right?)",
					undecipherable);
		}
		throw new IllegalArgumentException("the private key is not a PEM private key"
				+ (read != null ? " (it is a " + read.getClass().getSimpleName() + ")" : ""));
	}

	/** Signs a few bytes with the key and verifies them with the certificate: they are a pair. */
	private static void check(Credential credential) throws Exception {
		final String algorithm = "EC".equals(credential.key().getAlgorithm()) ? "SHA256withECDSA"
				: "RSA".equals(credential.key().getAlgorithm()) ? "SHA256withRSA" : null;
		if (algorithm == null) {
			throw new IllegalArgumentException(
					"the private key is a " + credential.key().getAlgorithm() + " key: only RSA and EC keys are taken");
		}
		final byte[] probe = "gebo".getBytes(StandardCharsets.UTF_8);
		final Signature signer = Signature.getInstance(algorithm);
		signer.initSign(credential.key());
		signer.update(probe);
		final byte[] signature = signer.sign();
		final Signature verifier = Signature.getInstance(algorithm);
		verifier.initVerify(credential.certificate().getPublicKey());
		verifier.update(probe);
		if (!verifier.verify(signature)) {
			throw new IllegalArgumentException("the private key is not the one of the certificate");
		}
	}

	private static SSLContext tlsOf(Credential credential) throws Exception {
		final char[] none = new char[0];
		final KeyStore keystore = KeyStore.getInstance("PKCS12");
		keystore.load(null, none);
		keystore.setKeyEntry("client", credential.key(), none, credential.chain());
		final KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
		keys.init(keystore, none);
		final SSLContext tls = SSLContext.getInstance("TLS");
		// the servers are trusted as for every other call of the platform
		tls.init(keys.getKeyManagers(), null, null);
		return tls;
	}

	private static boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}
}
