package com.lerihuira.sisacuy;

import com.lerihuira.sisacuy.model.Animal;
import com.lerihuira.sisacuy.model.Empadre;
import com.lerihuira.sisacuy.model.Poza;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class ZootecniaTest {

    @Test
    public void testAptitudComercialPesoMinimo900g() {
        Animal cuyApto = new Animal();
        cuyApto.setEstado("Activo");
        cuyApto.setPesoActual(980.0);
        assertTrue(cuyApto.esAptoComercial());

        Animal cuyBajoPeso = new Animal();
        cuyBajoPeso.setEstado("Activo");
        cuyBajoPeso.setPesoActual(870.0);
        assertFalse(cuyBajoPeso.esAptoComercial());
    }

    @Test
    public void testControlAforoSobrepoblacion() {
        Poza poza = new Poza();
        poza.setAforoMaximo(35);
        poza.actualizarEstado(36);
        assertEquals("Sobrecargado", poza.getEstado());
    }

    @Test
    public void testCalculoFechaEstimadaParto() {
        Empadre empadre = new Empadre();
        empadre.setFechaInicio(LocalDate.of(2026, 10, 13));
        assertEquals(LocalDate.of(2026, 12, 19), empadre.calcularFechaParto(67));
    }
}