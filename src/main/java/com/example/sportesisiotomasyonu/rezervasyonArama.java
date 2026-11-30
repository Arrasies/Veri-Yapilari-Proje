package com.example.sportesisiotomasyonu;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class rezervasyonArama {
    private RezervasyonListesi liste;
    public rezervasyonArama(RezervasyonListesi liste){
        this.liste=liste;
    } 
    public List<Rezervasyon> musteriyeGoreAra(int musteriId){
        List<Rezervasyon> sonuc = new ArrayList<>();
        RezervasyonDugumu mevcut = liste.getBas();
        while (mevcut!=null){
            Rezervasyon rezervasyon = mevcut.getVeri();
            if(rezervasyon.getMusteri().getMusteriId()==musteriId){
                sonuc.add(rezervasyon);
            }
            mevcut=mevcut.getSonraki(); 
        }
        return sonuc;
    }
    public List<Rezervasyon> alanaTuruneGoreAra(String tur){
        List<Rezervasyon> sonuc =new ArrayList<>();
        RezervasyonDugumu mevcut= liste.getBas();
        while(mevcut!=null){
            Rezervasyon rezervasyon= mevcut.getVeri();
            if (rezervasyon.getAlani().getAlanTuru().equals(tur)){
                sonuc.add(rezervasyon);
            }
        }
        return sonuc;

    }
    public List<Rezervasyon> tariheGoreAra(String tarih){
        List<Rezervasyon> sonuc= new ArrayList<>();
        RezervasyonDugumu mevcut = liste.getBas();
        while(mevcut!=null){
            Rezervasyon rezervasyon= mevcut.getVeri();
            if(rezervasyon.getZamani().getTarih().equals(tarih)){
                sonuc.add(rezervasyon);
            }
        }
        return sonuc;
    }
    public List<Rezervasyon> uygunZamanaGoreAra(int alanId,String tarih){
        List<Rezervasyon> sonuc= new ArrayList<>();
        RezervasyonDugumu mevcut= liste.getBas();
        while(mevcut!=null){
            Rezervasyon rezervasyon= mevcut.getVeri();
            if(rezervasyon.getAlani().getAlanId()==alanId && rezervasyon.getZamani().getTarih().equals(tarih)){
                sonuc.add(rezervasyon);
            }
            mevcut=mevcut.getSonraki();
        }
        return sonuc;
    }

}
