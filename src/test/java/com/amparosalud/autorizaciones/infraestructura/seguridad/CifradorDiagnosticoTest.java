package com.amparosalud.autorizaciones.infraestructura.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;

import com.amparosalud.autorizaciones.dominio.Diagnostico;
import org.junit.jupiter.api.Test;

class CifradorDiagnosticoTest {

	private static final Diagnostico DIAGNOSTICO = new Diagnostico("K80.2");

	private final CifradorDiagnostico cifrador = conClave(new byte[32]);

	@Test
	void recuperaElValorOriginal() {
		assertThat(cifrador.convertToEntityAttribute(cifrador.convertToDatabaseColumn(DIAGNOSTICO)))
			.isEqualTo(DIAGNOSTICO);
	}

	@Test
	void elMismoDiagnosticoSeCifraDistintoCadaVez() {
		assertThat(cifrador.convertToDatabaseColumn(DIAGNOSTICO))
			.isNotEqualTo(cifrador.convertToDatabaseColumn(DIAGNOSTICO));
	}

	@Test
	void detectaUnDatoAlterado() {
		byte[] datos = Base64.getDecoder().decode(cifrador.convertToDatabaseColumn(DIAGNOSTICO));
		datos[datos.length - 1] ^= 1;

		assertThatThrownBy(() -> cifrador.convertToEntityAttribute(Base64.getEncoder().encodeToString(datos)))
			.isInstanceOf(IllegalStateException.class);
	}

	@Test
	void exigeUnaClaveDe32Bytes() {
		assertThatThrownBy(() -> conClave(new byte[16])).isInstanceOf(IllegalArgumentException.class);
	}

	private static CifradorDiagnostico conClave(byte[] clave) {
		return new CifradorDiagnostico(
				new PropiedadesSeguridad("clinica", "asesor", Base64.getEncoder().encodeToString(clave)));
	}

}
