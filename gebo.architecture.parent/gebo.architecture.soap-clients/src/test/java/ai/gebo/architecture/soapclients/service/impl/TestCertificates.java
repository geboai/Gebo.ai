/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.secrets.model.GeboX509CertificateContent;

/** Certificates made for the tests, and the secrets that hold them. */
final class TestCertificates {

	record Made(KeyPair keys, X509Certificate certificate) {
	}

	private TestCertificates() {
	}

	static Made rsa(String commonName) throws Exception {
		final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
		generator.initialize(2048);
		return made(generator.generateKeyPair(), commonName, "SHA256withRSA");
	}

	static Made ec(String commonName) throws Exception {
		final KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
		generator.initialize(256);
		return made(generator.generateKeyPair(), commonName, "SHA256withECDSA");
	}

	private static Made made(KeyPair keys, String commonName, String algorithm) throws Exception {
		final X500Name name = new X500Name("CN=" + commonName);
		final JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(name,
				BigInteger.valueOf(System.nanoTime()), new Date(System.currentTimeMillis() - 60_000),
				new Date(System.currentTimeMillis() + 86_400_000), name, keys.getPublic());
		builder.addExtension(Extension.subjectAlternativeName, false,
				new GeneralNames(new GeneralName[] { new GeneralName(GeneralName.iPAddress, "127.0.0.1"),
						new GeneralName(GeneralName.dNSName, "localhost") }));
		final X509Certificate certificate = new JcaX509CertificateConverter()
				.getCertificate(builder.build(new JcaContentSignerBuilder(algorithm).build(keys.getPrivate())));
		return new Made(keys, certificate);
	}

	/** A secret with the certificate and its key in PEM. */
	static GeboX509CertificateContent pem(Made made) throws Exception {
		final GeboX509CertificateContent content = new GeboX509CertificateContent();
		content.setCertificate(pem("CERTIFICATE", made.certificate().getEncoded()));
		content.setPrivateKey(pem("PRIVATE KEY", made.keys().getPrivate().getEncoded()));
		return content;
	}

	/** A secret with the certificate and its key in a PKCS#12 keystore. */
	static GeboX509CertificateContent pkcs12(Made made, String password) throws Exception {
		final KeyStore keystore = KeyStore.getInstance("PKCS12");
		keystore.load(null, null);
		keystore.setKeyEntry("me", made.keys().getPrivate(), password.toCharArray(),
				new X509Certificate[] { made.certificate() });
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		keystore.store(out, password.toCharArray());
		final GeboX509CertificateContent content = new GeboX509CertificateContent();
		content.setPkcs12(Base64.getEncoder().encodeToString(out.toByteArray()));
		content.setPassword(password);
		return content;
	}

	static String pem(String kind, byte[] der) {
		return "-----BEGIN " + kind + "-----\n" + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der)
				+ "\n-----END " + kind + "-----\n";
	}

	static <T> ObjectProvider<T> provider(T bean) {
		return new ObjectProvider<T>() {
			@Override
			public T getObject() {
				return bean;
			}

			@Override
			public T getIfAvailable() {
				return bean;
			}

			@Override
			public Iterator<T> iterator() {
				return bean == null ? List.<T>of().iterator() : List.of(bean).iterator();
			}
		};
	}
}
