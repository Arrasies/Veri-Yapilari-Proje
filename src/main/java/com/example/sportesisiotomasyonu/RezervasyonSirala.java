package com.example.sportesisiotomasyonu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RezervasyonSirala {

	private List<Rezervasyon> birlestir(List<Rezervasyon> sol, List<Rezervasyon> sag, Comparator<Rezervasyon> kural) {
		List<Rezervasyon> sonuc = new ArrayList<>();
		int i = 0;
		int j = 0;

		while (i < sol.size() && j < sag.size()) {
			if (kural.compare(sol.get(i), sag.get(j)) <= 0) {
				sonuc.add(sol.get(i));
				i++;
			} else {
				sonuc.add(sag.get(j));
				j++;
			}
		}
		while (i < sol.size()) {
			sonuc.add(sol.get(i));
			i++;
		}
		while (j < sag.size()) {
			sonuc.add(sag.get(j));
			j++;
		}
		return sonuc;
	}

	private List<Rezervasyon> mergeSort(List<Rezervasyon> liste, Comparator<Rezervasyon> kural) {
		if (liste.size() <= 1) {
			return liste;
		}
		int orta = liste.size() / 2;

		List<Rezervasyon> sol = liste.subList(0, orta);
		List<Rezervasyon> sag = liste.subList(orta, liste.size());

		List<Rezervasyon> solSirali = mergeSort(sol, kural);
		List<Rezervasyon> sagSirali = mergeSort(sag, kural);
		return birlestir(solSirali, sagSirali, kural);
	}

	public List<Rezervasyon> baslangicaGoreSirala(List<Rezervasyon> liste) {
		Comparator<Rezervasyon> kural = (a, b) -> {
			int tarihSonucu = a.getZamani().getTarih().compareTo(b.getZamani().getTarih());
			if (tarihSonucu != 0) {
				return tarihSonucu;
			}
			return Integer.compare(a.getZamani().getBaslangicSaati(), b.getZamani().getBaslangicSaati());
		};
		return mergeSort(liste, kural);

	}

	public List<Rezervasyon> ucreteGoreSirala(List<Rezervasyon> liste) {
		Comparator<Rezervasyon> kural = (a, b) -> Double.compare(a.ucretHesapla(), b.ucretHesapla());
		return mergeSort(liste, kural);
	}

}
