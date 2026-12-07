package eglence;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MenuScreen extends Screen {
    private static int sayfa = 0;
    private int sira;
    private String bilgi = "";

    public MenuScreen() {
        super(Component.literal("Eglence Mod"));
    }

    @Override
    protected void init() {
        sira = 0;
        String[] sayfalar = {"Genel", "X-ray", "Sandik", "Ekstra"};
        for (int i = 0; i < sayfalar.length; i++) {
            final int hedef = i;
            String ad = sayfa == i ? "§b§l" + sayfalar[i] : "§7" + sayfalar[i];
            addRenderableWidget(Button.builder(Component.literal(ad), b -> {
                sayfa = hedef;
                rebuildWidgets();
            }).bounds(width / 2 - 153 + i * 77, 24, 75, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("\u00a7cHepsini kapat"), b -> hepsiniKapat())
                .bounds(width / 2 - 75, 174, 150, 20).build());

        if (sayfa == 0) {
            anahtar("X-ray (R)", "xray", false);
            anahtar("Sandik ESP (B)", "esp", false);
            anahtar("Ucma (V)", "ucma", false);
            anahtar("Hizli kosma", "hiz", false);
            anahtar("Otomatik kosma", "sprint", false);
            anahtar("Gece gorusu", "gece", false);
            secenek("Kosma hizi", "hizKat", new int[] {150, 200, 300}, 150, "%");
            secenek("Ucma hizi", "ucmaKat", new int[] {100, 200, 400}, 100, "%");
        } else if (sayfa == 1) {
            anahtar("Elmas", "elmas", true);
            anahtar("Zumrut", "zumrut", true);
            anahtar("Altin", "altin", true);
            anahtar("Demir", "demir", false);
            anahtar("Kiziltas", "kizil", false);
            anahtar("Lapis", "lapis", false);
            anahtar("Antik kalinti", "kalinti", true);
            secenek("Mesafe", "mesafe", new int[] {24, 48, 64}, 24, " blok");

            int y = 54 + ((sira + 1) / 2) * 22 + 6;
            EditBox kutu = new EditBox(font, width / 2 - 153, y, 150, 20, Component.literal("Blok adi"));
            kutu.setMaxLength(80);
            kutu.setHint(Component.literal("ornek: spawner"));
            addRenderableWidget(kutu);
            addRenderableWidget(Button.builder(Component.literal("Blok ekle"), b -> ekle(kutu.getValue()))
                    .bounds(width / 2 + 3, y, 73, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Temizle"), b -> {
                Ayarlar.yazi("ozel", "");
                bilgi = "Eklenen bloklar silindi";
            }).bounds(width / 2 + 80, y, 73, 20).build());
        } else if (sayfa == 2) {
            anahtar("Sandik", "k_sandik", true);
            anahtar("Fici", "k_fici", true);
            anahtar("Ender sandigi", "k_ender", true);
            anahtar("Shulker", "k_shulker", true);
            anahtar("Firin", "k_firin", false);
            anahtar("Huni / firlatici", "k_huni", false);
            anahtar("Canavar yaratici", "k_spawner", true);
            anahtar("Icini boya", "dolgu", true);
        } else {
            anahtar("Ekran bilgisi", "hud", true);
            anahtar("Canavar goster", "canavar", false);
            anahtar("Hayvan goster", "hayvan", false);
            anahtar("Esya goster", "esya", false);
            anahtar("Yuksek ziplama", "zipla", false);
            anahtar("Blok tirmanma", "adim", false);
            anahtar("Olum yeri isareti", "olum", true);
        }
    }

    private void hepsiniKapat() {
        for (String ayar : new String[] {"xray", "esp", "ucma", "hiz", "sprint", "gece",
                "canavar", "hayvan", "esya", "zipla", "adim"}) {
            Ayarlar.yazi(ayar, "false");
        }
        rebuildWidgets();
        bilgi = "Tum hileler kapatildi";
    }

    private void ekle(String girdi) {
        Identifier id = Identifier.tryParse(girdi.trim().toLowerCase(java.util.Locale.ROOT));
        if (id == null || girdi.isBlank() || BuiltInRegistries.BLOCK.getOptional(id).isEmpty()) {
            bilgi = "Boyle bir blok yok (Ingilizce adini yaz)";
            return;
        }
        String eski = Ayarlar.yaziOku("ozel");
        Ayarlar.yazi("ozel", eski.isEmpty() ? id.toString() : eski + "," + id);
        bilgi = "Eklendi: " + id;
    }

    private void anahtar(String ad, String ayar, boolean varsayilan) {
        dugme(() -> ad + ": " + (Ayarlar.acik(ayar, varsayilan) ? "§aACIK" : "§cKAPALI"),
                () -> Ayarlar.cevir(ayar, varsayilan));
    }

    private void secenek(String ad, String ayar, int[] degerler, int varsayilan, String birim) {
        dugme(() -> ad + ": " + "§e" + Ayarlar.sayi(ayar, varsayilan) + birim, () -> {
            int simdi = Ayarlar.sayi(ayar, varsayilan);
            int sonraki = degerler[0];
            for (int i = 0; i < degerler.length - 1; i++) {
                if (degerler[i] == simdi) sonraki = degerler[i + 1];
            }
            Ayarlar.yazi(ayar, String.valueOf(sonraki));
        });
    }

    private void dugme(Supplier<String> yazi, Runnable tiklayinca) {
        int x = width / 2 - 153 + (sira % 2) * 156;
        int y = 54 + (sira / 2) * 22;
        sira++;
        addRenderableWidget(Button.builder(Component.literal(yazi.get()), b -> {
            tiklayinca.run();
            b.setMessage(Component.literal(yazi.get()));
        }).bounds(x, y, 150, 20).build());
    }

    // Dugmelerin arkasindaki panel
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int sol = width / 2 - 163;
        int sag = width / 2 + 163;
        g.fill(sol - 1, 3, sag + 1, 213, 0xFF00C8FF);   // cerceve
        g.fill(sol, 4, sag, 212, 0xF0101420);           // govde
        g.fill(sol, 4, sag, 21, 0xFF16324A);            // baslik
        g.fill(sol, 48, sag, 49, 0xFF00C8FF);           // ayirici
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "\u00a7l" + title.getString(), width / 2, 9, 0xFF00E5FF);
        g.drawCenteredString(font, bilgi, width / 2, 199, 0xFFFFFF55);
    }

    @Override
    public void removed() {
        Ayarlar.kaydet();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
