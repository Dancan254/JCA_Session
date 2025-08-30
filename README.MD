# Java Cryptography Architecture (JCA)

## What is Cryptography?
Imagine you want to send a message to someone, but you don't want anyone else to read it.
It refers to the process of securing information by transforming it into an unreadable format for unauthorized users while allowing authorized users to access the original information.
It is like having a secret code that:
- scrambles your message so that others cannot read it
- Unscrambles the message so that your friend can read it

**Example**
```text
    Your message: "Meet me at the coffee shop at 3 PM"
    After encryption: "X7#mK9$pL2@vN4&qR8*tY1"
    Your friend decrypts it back to: "Meet me at the coffee shop at 3 PM"
```
### Key Concepts
- Plain text - Original, readable data
- Cipher text - Encrypted, unreadable data
- Algorithm - Mathematical procedure for encryption/decryption
- Key - Secret value used to with algorithm to encrypt/decrypt data
- Hash - Fixed-size output from a hash function, used for data integrity. The hash cannot be reversed.
- Signature - Digital signature, used to verify the authenticity of data.
- Public key - Public key is used to encrypt data.
- Private key - Private key is used to decrypt data.

**Types of Cryptography**   
**Symmetric Cryptography** - think of it like a house key where the same key locks and unlocks all the doors in the house.  
When to use it: Need for fast encryption of larger files, databases      
Algorithms: AES is the most recommended algorithm, DES is deprecated, 3DES, Blowfish.   

**Sample**
```text
    You: "Hello" + key123 = "x7mk9"
    Friend: "x7mk9" + key123 = "Hello"
    both use the same key for encryption and decryption
```
**Asymmetric Cryptography** - Think of it like a mailbox where anyone can put mail in(public key) and only you can take it out (private key).
When to use it: Secure communicatio with strangers, digital signatures  
Algorithms: RSA(most common), ECC(newer, but faster), DSA.
*Sample**   
```text
    Your friend: "Hello" + YourPublicKey = "X7mK9"
    You: "X7mK9" + YourPrivateKey = "Hello"
    (Two different keys!)
```

**Hashing** - Hashing is a one-way function that takes an input and produces a fixed-size output.
It is used to verify the integrity of data.
When to use: Password storage, data integrity checking, digital signatures 
Algorithms: SHA-256 (recommended), MD5 (old, avoid), SHA-384
```text
    "Hello" + SHA-256 = "X7mK9$pL2@vN4&qR8*tY1"
    "Hello" + MD5 = "X7mK9$pL2@vN4&qR8*tY1"
    (Two different hashes!)  
```
## What is JCA?
JCA is a java's built in framework that provides:
- Standardized APIs for cryptographic algorithms
- Provider-based architecture for different implementations
- Support for various cryptographic algorithms and protocols

**JCE vs JCA**
- **JCA**: Core framework and APIs for cryptographic algorithms
- **JCE**: Java Cryptography Extension (JCE) - Extended functionality including encryption

## Why JCA Exists
**JCA** was created to address the following problems:  
- No standardized cryptographic APIs in Java  
- Developers had to use proprietary libraries  
- Inconsistent implementations across platforms  
- Difficult to switch between different cryptographic providers 

### Benefits of JCA
- Standardization: Uniform API across all Java platforms
- Provider Independence: Switch implementations without code changes
- Security: Vetted, tested cryptographic implementations
- Extensibility: Add custom cryptographic providers
- Performance: Optimized implementations for different platforms  
## JCA Architecture

### Core components
**Engine class**      
Engine classes are high-level APIs that provide a uniform interface to the underlying cryptographic implementations.
- MessageDigest - Create the hash values of the data
- Cipher - Performs encryption and decryption
- Signature - creates and verifies digital signatures
- KeyGenerator - Generates Symmetric keys
- KeyPairGenerator - Generates asymmetric keys
- KeyStore - manages cryptographic keys and certificates
- SecureRandom - Generates cryptographically strong random numbers

**Provider Architecture**   
**Cryptographic Service Provider (CSP)** - A package that implements the cryptographic algorithms and protocols.

**Default Providers in Oracle JDK**
- Sun - Basic cryptographic servies
- SunJCE - Encryption algos
- SunRsaSign - RSA signatures
- SunJSSE - SSL/TLS implementations
- SunPCSC - Smart card support
  
### Algorithm Parameter Classes
**Classes that encapsulate algorithm-specific parameters:**
- AlgorithmParameterSpec: Interface for algorithm parameters
- IvParameterSpec: Initialization Vector parameters
- RSAKeyGenParameterSpec: RSA key generation parameters
### Cryptographic Modes and Padding
**Cipher Modes**
- ECB (Electronic Codebook): Simple but insecure for most uses
- CBC (Cipher Block Chaining): Each block depends on previous block
- GCM (Galois/Counter Mode): Provides authentication and encryption
- CTR (Counter Mode): Turns block cipher into stream cipher

**Padding Schemes**
- PKCS5Padding: Standard padding for block ciphers
- NoPadding: No padding applied
- OAEPPadding: Optimal Asymmetric Encryption Padding for RSA

# Demo Time, who says No?

