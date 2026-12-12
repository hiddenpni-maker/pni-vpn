package masque

import (
	"bytes"
	"crypto/x509"
	"encoding/base64"
	"encoding/pem"
	"errors"
	"strings"
)

// makePeerPubKeyVerifier returns a TLS VerifyPeerCertificate callback that pins
// Cloudflare's enrolled MASQUE edge SubjectPublicKeyInfo (SPKI DER) public key.
// If peerPubKey is empty (legacy identity without peer key), pinning is skipped gracefully.
func makePeerPubKeyVerifier(peerPubKey string) func(rawCerts [][]byte, verifiedChains [][]*x509.Certificate) error {
	expectedSPKI := decodePeerSPKI(peerPubKey)
	if len(expectedSPKI) == 0 {
		return nil
	}
	return func(rawCerts [][]byte, _ [][]*x509.Certificate) error {
		if len(rawCerts) == 0 {
			return errors.New("masque: server presented no TLS certificate")
		}
		cert, err := x509.ParseCertificate(rawCerts[0])
		if err != nil {
			return errors.New("masque: failed to parse peer TLS certificate")
		}
		if !bytes.Equal(cert.RawSubjectPublicKeyInfo, expectedSPKI) {
			return errors.New("masque: peer public key pin mismatch (possible MITM)")
		}
		return nil
	}
}

func decodePeerSPKI(raw string) []byte {
	s := strings.TrimSpace(raw)
	if s == "" {
		return nil
	}
	if strings.Contains(s, "BEGIN PUBLIC KEY") {
		if blk, _ := pem.Decode([]byte(s)); blk != nil {
			return blk.Bytes
		}
		return nil
	}
	b, err := base64.StdEncoding.DecodeString(s)
	if err != nil {
		return nil
	}
	return b
}
