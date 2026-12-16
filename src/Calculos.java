public class Calculos {
    public static double productividad(double loc, double horas) {
        return loc / horas;
    }

    public static double densidadDefectos(int defectos, double loc) {
        return defectos / (loc / 1000);
    }

    public static double rendimiento(int removidos, int presentes) {
        return removidos * 100.0 / presentes;
    }

    // Devuelve {B0, B1, r2}
    public static double[] regresion(double[] x, double[] y) {
        int n = x.length;
        double mx = 0, my = 0;
        for (int i = 0; i < n; i++) {
            mx += x[i] / n;
            my += y[i] / n;
        }
        double sxy = 0, sxx = 0, syy = 0;
        for (int i = 0; i < n; i++) {
            sxy += (x[i] - mx) * (y[i] - my);
            sxx += (x[i] - mx) * (x[i] - mx);
            syy += (y[i] - my) * (y[i] - my);
        }
        double b1 = sxy / sxx;
        return new double[] { my - b1 * mx, b1, sxy * sxy / (sxx * syy) };
    }

    public static double valorGanado(double[] horas, boolean[] terminada) {
        double total = 0, ganado = 0;
        for (int i = 0; i < horas.length; i++) {
            total += horas[i];
            if (terminada[i]) ganado += horas[i];
        }
        return ganado * 100 / total;
    }
}
