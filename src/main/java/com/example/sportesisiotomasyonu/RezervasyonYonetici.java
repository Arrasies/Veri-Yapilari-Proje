package com.example.sportesisiotomasyonu;

import java.io.*;
import java.util.List;

public class RezervasyonYonetici {
    private RezervasyonListesi rezervasyonListesi;
    private SporAlaniHashMap sporAlanlari;
    private MusteriYoneticisi musteriYoneticisi;
    private MusaitlikKontrol musaitlikKontrol;
    private UcretHesaplayici ucretHesaplayici;

    private String dosyaYolu;
    private int sonrakiId;

    public RezervasyonYonetici(SporAlaniHashMap sporAlanlari, MusteriYoneticisi musteriYoneticisi, String dosyaYolu) {
        this.rezervasyonListesi = new RezervasyonListesi();
        this.sporAlanlari = sporAlanlari;
        this.musteriYoneticisi = musteriYoneticisi;
        this.musaitlikKontrol = new MusaitlikKontrol();
        this.ucretHesaplayici = new UcretHesaplayici();
        this.dosyaYolu = dosyaYolu;
        this.sonrakiId = 1;

        dosyadanYukle();
    }

    public Rezervasyon rezervasyonOlustur(int musteriId, int alanId, RezervasyonZamani zaman){
        Musteri musteri = musteriYoneticisi.musteriAra(musteriId);
        if (musteri==null){
            throw new IllegalArgumentException("Müşteri bulunamadı! ID " +musteriId);
        }

        SporAlani alan = sporAlanlari.alanAra(alanId);
        if (alan==null){
            throw new IllegalArgumentException("Spor alanı bulunamadı! ID " +alanId);
        }
        if (!musaitlikKontrol.uygunMu(alan, zaman)){
            throw new IllegalArgumentException("Seçilen tarih ve saatte bu spor alanı müsait değil!");
        }

        Rezervasyon yeniRezervasyon = new Rezervasyon(sonrakiId++, musteri, alan, zaman);
        rezervasyonListesi.ekle(yeniRezervasyon);
        dosyayaKaydet();
        return yeniRezervasyon;
    }

    public boolean rezervasyonIptalEt(int rezervasyonId){
        boolean silindi = rezervasyonListesi.sil(rezervasyonId);
        if (silindi){
            dosyayaKaydet();
        }
        return silindi;
    }

    public boolean rezervasyonGuncelle(int rezervasyonId, int yeniAlanId, RezervasyonZamani yeniZaman){
        Rezervasyon eski = rezervasyonListesi.getir(rezervasyonId);
        if (eski == null) {
            return false;
        }
        SporAlani yeniAlan = sporAlanlari.alanAra(yeniAlanId);
        if (yeniAlan == null) {
            throw new IllegalArgumentException("Spor alanı bulunamadı! ID: " + yeniAlanId);
        }
        rezervasyonListesi.sil(rezervasyonId);
        if (!musaitlikKontrol.uygunMu(yeniAlan, yeniZaman)) {
            rezervasyonListesi.ekle(eski);
            throw new IllegalStateException("Yeni seçilen zaman dilimi müsait değil!");
    }
        Rezervasyon guncel = new Rezervasyon(rezervasyonId, eski.getMusteri(), yeniAlan, yeniZaman);
        rezervasyonListesi.ekle(guncel);
        dosyayaKaydet();
        return true;
}

    public Rezervasyon rezervasyonGetir(int id) {
        return rezervasyonListesi.getir(id);
    }
    public List<Rezervasyon> tumRezervasyonlariListele() {
        return rezervasyonListesi.tumunuListele();
    }

    public List<RezervasyonZamani> uygunZamanlariGetir(int alanId, String tarih) {
        SporAlani alan = sporAlanlari.alanAra(alanId);
        if (alan == null) {
            throw new IllegalArgumentException("Spor alanı bulunamadı! ID: " + alanId);
        }
        return musaitlikKontrol.uygunZamanlariBul(alan, tarih);
    }

    public void dosyadanYukle() {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            return;
        }
        rezervasyonListesi.temizle();
        int maxId = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (satir.isBlank()) continue;

                String[] parcalar = satir.split(";");
                if (parcalar.length != 6) continue;

                int id = Integer.parseInt(parcalar[0].trim());
                int musteriId = Integer.parseInt(parcalar[1].trim());
                int alanId = Integer.parseInt(parcalar[2].trim());
                String tarih = parcalar[3].trim();
                int baslangic = Integer.parseInt(parcalar[4].trim());
                int bitis = Integer.parseInt(parcalar[5].trim());

                Musteri musteri = musteriYoneticisi.musteriAra(musteriId);
                SporAlani alan = sporAlanlari.alanAra(alanId);

                if (musteri != null && alan != null) {
                    RezervasyonZamani zaman = new RezervasyonZamani(tarih, baslangic, bitis);
                    Rezervasyon rez = new Rezervasyon(id, musteri, alan, zaman);
                    rezervasyonListesi.ekle(rez);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
            this.sonrakiId = maxId + 1;
        } catch (IOException | NumberFormatException e) {
            System.err.println("Dosyadan okuma hatası: " + e.getMessage());
        }
    }

    public void dosyayaKaydet() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosyaYolu, false))) {
            RezervasyonDugumu gecici = rezervasyonListesi.getBas();
            while (gecici != null) {
                Rezervasyon r = gecici.getVeri();
                String satir = r.getId() + ";"
                        + r.getMusteri().getMusteriId() + ";"
                        + r.getAlani().getAlanId() + ";"
                        + r.getZamani().getTarih() + ";"
                        + r.getZamani().getBaslangicSaati() + ";"
                        + r.getZamani().getBitisSaati();
                writer.write(satir);
                writer.newLine();
                gecici = gecici.getSonraki();
            }
        } catch (IOException e) {
            System.err.println("Dosyaya yazma hatası: " + e.getMessage());
        }
    }
    public RezervasyonListesi getRezervasyonListesi() {
        return rezervasyonListesi;
    }

    public SporAlaniHashMap getSporAlanlari() {
        return sporAlanlari;
    }

    public MusteriYoneticisi getMusteriYoneticisi() {
        return musteriYoneticisi;
    }

    public MusaitlikKontrol getMusaitlikKontrol() {
        return musaitlikKontrol;
    }

    public UcretHesaplayici getUcretHesaplayici() {
        return ucretHesaplayici;
    }
}