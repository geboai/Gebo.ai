/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.secrets.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * An X.509 certificate with its private key: the identity the platform proves to a
 * service, as the client certificate of a TLS connection (mutual TLS) or as the key
 * that signs a message (WS-Security X.509 signature).
 *
 * <p>
 * It is given either as PEM texts - the certificate, followed by the certificates of
 * its chain when the service wants them, and the private key (PKCS#8, PKCS#1 or SEC1,
 * encrypted or not) - or as a PKCS#12 keystore (.p12, .pfx), in base64. The password
 * opens the encrypted private key or the keystore.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GeboX509CertificateContent extends AbstractGeboSecretContent {

	/** The certificate in PEM, the certificates of its chain after it; null when a keystore is given. */
	private String certificate = null;

	/** The private key of the certificate in PEM; null when a keystore is given. */
	private String privateKey = null;

	/** The PKCS#12 keystore in base64, instead of the PEM texts. */
	private String pkcs12 = null;

	/** The password of the encrypted private key or of the keystore; null when there is none. */
	private String password = null;

	/** The alias of the key in the keystore, when it has more than one; null: the first key. */
	private String alias = null;

	@Override
	public GeboSecretType type() {
		return GeboSecretType.X509_CERTIFICATE;
	}
}
