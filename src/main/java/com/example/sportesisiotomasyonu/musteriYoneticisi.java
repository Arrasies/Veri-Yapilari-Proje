package com.example.sportesisiotomasyonu;


public class musteriYoneticisi {
    private Musteri[] musteriListesi = new Musteri[30];
    private int musteriSayisi = 0;
    
    public void musteriEkle(Musteri m) {
        if (musteriSayisi < 100) {
            musteriListesi[musteriSayisi] = m;
            musteriSayisi++;
         }
    }
    public void musteriSil(int id) {
        for (int i = 0; i < musteriSayisi; i++) {

            if (musteriListesi[i].getMusteriId() == id) {

                for (int j = i; j < musteriSayisi - 1; j++) {
                    musteriListesi[j] = musteriListesi[j + 1];
                }

                musteriListesi[musteriSayisi - 1] = null;
                musteriSayisi--;
                return;
            }
        }
    }
    public void musteriGuncelle(Musteri m) {
        for (int i = 0; i < musteriSayisi; i++) {

            if (musteriListesi[i].getMusteriId() == m.getMusteriId()) {
                musteriListesi[i] = m;
                return;
           }
        }
   }
    public Musteri musteriAra(int musteriId) {
        for (int i = 0; i < musteriSayisi; i++) {

            if (musteriListesi[i].getMusteriId() == musteriId) {
                return musteriListesi[i];

            }
        }
        return null;
    }
    public void musteriListele() {
        for (int i = 0; i < musteriSayisi; i++) {
            System.out.println(musteriListesi[i].getAdSoyad());
        }
    }
}
