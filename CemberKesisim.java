import java.util.Scanner;

public class CemberKesisim {

    // Çember: merkez (x, y) ve yarıçap r
    static class Cember {
        double x, y, r;
        Cember(double x, double y, double r) {
            this.x = x;
            this.y = y;
            this.r = r;
        }

        // Verilen nokta çemberin içinde (veya üzerinde) mi?
        boolean icindeMi(double px, double py) {
            double dx = px - x, dy = py - y;
            return dx * dx + dy * dy <= r * r + 1e-12;
        }
    }

    // Merkezler arası uzaklık
    static double merkezUzaklik(Cember a, Cember b) {
        return Math.hypot(a.x - b.x, a.y - b.y);
    }

    // 1. AŞAMA: Kesişme şartı
    static boolean kesisirMi(Cember a, Cember b) {
        double d = merkezUzaklik(a, b);
        return d < a.r + b.r;   // d >= r1 + r2 ise ayrık ya da sadece teğet (alan 0)
    }

    // Kesişim bölgesinin analitik (tam) alanı - kıyaslama için
    static double tamKesisimAlani(Cember a, Cember b) {
        double d = merkezUzaklik(a, b);
        if (d >= a.r + b.r) return 0;                       // kesişmiyor
        if (d <= Math.abs(a.r - b.r)) {                     // biri diğerinin içinde
            double kucuk = Math.min(a.r, b.r);
            return Math.PI * kucuk * kucuk;
        }
        double r1 = a.r, r2 = b.r;
        double p1 = r1 * r1 * Math.acos((d * d + r1 * r1 - r2 * r2) / (2 * d * r1));
        double p2 = r2 * r2 * Math.acos((d * d + r2 * r2 - r1 * r1) / (2 * d * r2));
        double p3 = 0.5 * Math.sqrt((-d + r1 + r2) * (d + r1 - r2) * (d - r1 + r2) * (d + r1 + r2));
        return p1 + p2 - p3;
    }

    // 2. AŞAMA: Kesişim bölgesine kaç tane küçük (kare) parça tam sığar?
    static long parcaSayisi(Cember a, Cember b, double parcaAlani) {
        double kenar = Math.sqrt(parcaAlani);   // kare parçanın kenarı

        // Kesişim bölgesini içine alan dikdörtgen (sınırlayıcı kutu)
        double minX = Math.max(a.x - a.r, b.x - b.r);
        double maxX = Math.min(a.x + a.r, b.x + b.r);
        double minY = Math.max(a.y - a.r, b.y - b.r);
        double maxY = Math.min(a.y + a.r, b.y + b.r);

        // Kutuya yan yana kaç kare sığar? (indeks kullanıyoruz, böylece x += kenar
        // ile oluşan kayan nokta birikim hatası olmaz)
        long sutun = (long) Math.floor((maxX - minX) / kenar + 1e-9);
        long satir = (long) Math.floor((maxY - minY) / kenar + 1e-9);

        long sayac = 0;
        for (long i = 0; i < sutun; i++) {
            for (long j = 0; j < satir; j++) {
                double x = minX + i * kenar;
                double y = minY + j * kenar;
                // Karenin 4 köşesi de iki çemberin de içindeyse kare tamamen sığar
                // (çemberler dışbükey olduğu için köşeler yeterlidir)
                if (tamIcindeMi(a, b, x, y, kenar)) {
                    sayac++;
                }
            }
        }
        return sayac;
    }

    static boolean tamIcindeMi(Cember a, Cember b, double x, double y, double k) {
        double[][] koseler = {{x, y}, {x + k, y}, {x, y + k}, {x + k, y + k}};
        for (double[] p : koseler) {
            if (!a.icindeMi(p[0], p[1]) || !b.icindeMi(p[0], p[1])) return false;
        }
        return true;
    }

    // Hem 2.5 hem de 2,5 biçiminde (ve tam sayı) girilen değerleri okur
    static double sayiOku(Scanner sc) {
        while (true) {
            String s = sc.next().trim().replace(',', '.');
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.print("Geçersiz sayı, tekrar girin: ");
            }
        }
    }

    // Pozitif bir değer girilene kadar sorar
    static double pozitifOku(Scanner sc) {
        double v = sayiOku(sc);
        while (v <= 0) {
            System.out.print("Değer 0'dan büyük olmalı, tekrar girin: ");
            v = sayiOku(sc);
        }
        return v;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("1. çember (x y r): ");
        double x1 = sayiOku(sc), y1 = sayiOku(sc), r1 = pozitifOku(sc);
        Cember c1 = new Cember(x1, y1, r1);

        System.out.print("2. çember (x y r): ");
        double x2 = sayiOku(sc), y2 = sayiOku(sc), r2 = pozitifOku(sc);
        Cember c2 = new Cember(x2, y2, r2);

        if (!kesisirMi(c1, c2)) {
            System.out.println("Çemberler kesişmiyor.");
            return;
        }
        System.out.println("Çemberler kesişiyor.");

        System.out.print("Küçük parçanın alanı: ");
        double parcaAlani = pozitifOku(sc);

        long adet = parcaSayisi(c1, c2, parcaAlani);
        double yaklasik = adet * parcaAlani;
        double tam = tamKesisimAlani(c1, c2);

        System.out.println("Sığan parça sayısı      : " + adet);
        System.out.printf("Yaklaşık kesişim alanı  : %.4f%n", yaklasik);
        System.out.printf("Tam kesişim alanı       : %.4f%n", tam);
        if (tam > 0) {
            System.out.printf("Hata oranı              : %%%.2f%n", Math.abs(tam - yaklasik) / tam * 100);
        }
    }
}