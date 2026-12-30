package com.amparosalud.autorizaciones.infraestructura.seguridad;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.amparosalud.autorizaciones.dominio.Diagnostico;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

/** Cifra con AES-GCM. Formato guardado: base64(iv + texto cifrado + etiqueta). */
@Component
@Converter(autoApply = true)
public class CifradorDiagnostico implements AttributeConverter<Diagnostico, String> {

	private static final String ALGORITMO = "AES/GCM/NoPadding";

	private static final int BYTES_CLAVE = 32;

	private static final int BYTES_IV = 12;

	private static final int BITS_ETIQUETA = 128;

	private final SecureRandom aleatorio = new SecureRandom();

	private final SecretKey clave;

	public CifradorDiagnostico(PropiedadesSeguridad propiedades) {
		byte[] bytes = Base64.getDecoder().decode(propiedades.claveDiagnostico());
		if (bytes.length != BYTES_CLAVE) {
			throw new IllegalArgumentException("La clave del diagnóstico debe tener 32 bytes en base64");
		}
		this.clave = new SecretKeySpec(bytes, "AES");
	}

	@Override
	public String convertToDatabaseColumn(Diagnostico diagnostico) {
		if (diagnostico == null) {
			return null;
		}
		// Repetir un IV con la misma clave rompe la seguridad de GCM
		byte[] iv = new byte[BYTES_IV];
		aleatorio.nextBytes(iv);
		byte[] cifrado = aplicar(Cipher.ENCRYPT_MODE, iv, diagnostico.codigo().getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder()
			.encodeToString(ByteBuffer.allocate(iv.length + cifrado.length).put(iv).put(cifrado).array());
	}

	@Override
	public Diagnostico convertToEntityAttribute(String guardado) {
		if (guardado == null) {
			return null;
		}
		ByteBuffer datos = ByteBuffer.wrap(Base64.getDecoder().decode(guardado));
		byte[] iv = new byte[BYTES_IV];
		datos.get(iv);
		byte[] cifrado = new byte[datos.remaining()];
		datos.get(cifrado);
		return new Diagnostico(new String(aplicar(Cipher.DECRYPT_MODE, iv, cifrado), StandardCharsets.UTF_8));
	}

	private byte[] aplicar(int modo, byte[] iv, byte[] datos) {
		try {
			Cipher cipher = Cipher.getInstance(ALGORITMO);
			cipher.init(modo, clave, new GCMParameterSpec(BITS_ETIQUETA, iv));
			return cipher.doFinal(datos);
		}
		catch (GeneralSecurityException error) {
			throw new IllegalStateException("No se pudo cifrar o descifrar el diagnóstico", error);
		}
	}

}
