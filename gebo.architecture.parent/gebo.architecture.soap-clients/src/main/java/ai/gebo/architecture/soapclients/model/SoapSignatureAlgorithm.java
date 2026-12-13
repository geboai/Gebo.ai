/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


/** The algorithm a WS-Security X.509 signature is made with. */
public enum SoapSignatureAlgorithm {
	/** RSA with SHA-256, the digests SHA-256. */
	RSA_SHA256("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256", "http://www.w3.org/2001/04/xmlenc#sha256"),
	/** RSA with SHA-1, the digests SHA-1: for the services that take nothing else. */
	RSA_SHA1("http://www.w3.org/2000/09/xmldsig#rsa-sha1", "http://www.w3.org/2000/09/xmldsig#sha1"),
	/** ECDSA with SHA-256, the digests SHA-256: for the certificates of an EC key. */
	ECDSA_SHA256("http://www.w3.org/2001/04/xmldsig-more#ecdsa-sha256", "http://www.w3.org/2001/04/xmlenc#sha256");

	private final String signatureUri;
	private final String digestUri;

	SoapSignatureAlgorithm(String signatureUri, String digestUri) {
		this.signatureUri = signatureUri;
		this.digestUri = digestUri;
	}

	/** The URI of the signature method. */
	public String signatureUri() {
		return signatureUri;
	}

	/** The URI of the digest method of the references. */
	public String digestUri() {
		return digestUri;
	}
}
