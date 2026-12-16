import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CalculosTest {
    @Test
    void actividad4MetricasPSP() {
        assertEquals(30, Calculos.productividad(1200, 40), 0.01);
        assertEquals(15, Calculos.densidadDefectos(18, 1200), 0.01);
        assertEquals(64.29, Calculos.rendimiento(9, 14), 0.01);
    }

    @Test
    void actividad5Probe() {
        double[] x = {100, 200, 150, 300, 250};
        double[] y = {120, 230, 170, 340, 290};
        double[] r = Calculos.regresion(x, y);
        assertEquals(6, r[0], 0.01);
        assertEquals(1.12, r[1], 0.001);
        assertEquals(0.9987, r[2], 0.0001);
        assertEquals(207.6, r[0] + r[1] * 180, 0.01);
    }

    @Test
    void actividad6ValorGanado() {
        double[] horas = {10, 20, 15, 25, 30};
        boolean[] terminada = {true, true, false, true, false};
        assertEquals(55, Calculos.valorGanado(horas, terminada), 0.01);
    }
}
