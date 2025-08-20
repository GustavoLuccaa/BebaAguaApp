package com.example.exercicio2agua;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

public class AguaViewModel extends ViewModel {

    public static final int ML_POR_KG = 35; //constantes pra facilitar caso queira mudar
    public static final int ML_POR_COPO = 150;
    public static final int TOTAL_COPOS_UI = 16;

    private double pesoKg = 70.0;
    private int metaMl = (int) (pesoKg * ML_POR_KG);
    private int metaCopos = (int) Math.ceil((double) metaMl / ML_POR_COPO);

    private int totalTomados = 0;

    // --- Getters básicos ---
    public double getPesoKg() { return pesoKg; }
    public int getMetaMl() { return metaMl; }
    public int getMetaCopos() { return metaCopos; }
    public int getTotalTomados() { return totalTomados; }


    public int getFaltando() {
        int faltam = metaCopos - totalTomados;
        return Math.max(0, faltam);
    }

    public void setPesoKg(double novoPeso) {
        this.pesoKg = Math.max(0, novoPeso);
        recalcularMeta();
    }

    public void recalcularMeta() {
        this.metaMl = (int) Math.round(pesoKg * ML_POR_KG);
        this.metaCopos = (int) Math.ceil((double) metaMl / ML_POR_COPO);
    }

    public boolean podeRegistrarMais() {
        return getFaltando() > 0;
    }

    public void registrarCopo() {
        if (getFaltando() > 0) {
            totalTomados++;
        }
    }

    public void zerarTomados() {
        totalTomados = 0;
    }


    // Diz se os copos deve aparecer coloridos, dado o totalTomados atual.
    public boolean estaColoridoNaUI(int index) {
        int t = totalTomados;
        boolean aindaFalta = getFaltando() > 0;

        if (!aindaFalta) {
            return index < Math.min(t, TOTAL_COPOS_UI);
        }

        if (t < 16) {
            return index < t;
        }

        if (t <= 20) {
            // Reabre a 1ª fileira (0..3)
            if (index >= 4) return true;           // 12 últimos fixos coloridos
            int extra = t - 16;
            return index < extra;
        }

        if (index >= 8) return true;
        int extraCiclico = (t - 20) % 8;
        return index < extraCiclico;
    }

    public boolean ehIndiceClicavel(int index) {
        if (getFaltando() == 0) return false;

        int t = totalTomados;
        if (t < 16) {
            return index == t; //Deixa os cliques sequenciais,
        } else if (t <= 20) {   //se cliquei no primeiro preciso clicar no segundo.
            return index >= 0 && index < 4 && !estaColoridoNaUI(index);
        } else {
            return index >= 0 && index < 8 && !estaColoridoNaUI(index);
        }
    }

    private static final String K_PESO = "k_peso";
    private static final String K_META_ML = "k_meta_ml";
    private static final String K_META_COPOS = "k_meta_copos";
    private static final String K_TOTAL_TOMADOS = "k_total_tomados";

    public void salvarNoBundle(Bundle out) {
        out.putDouble(K_PESO, pesoKg);
        out.putInt(K_META_ML, metaMl);
        out.putInt(K_META_COPOS, metaCopos);
        out.putInt(K_TOTAL_TOMADOS, totalTomados);
    }

    public void restaurarDoBundle(@Nullable Bundle in) {
        if (in == null) return;
        pesoKg = in.getDouble(K_PESO, pesoKg);
        metaMl = in.getInt(K_META_ML, metaMl);
        metaCopos = in.getInt(K_META_COPOS, metaCopos);
        totalTomados = in.getInt(K_TOTAL_TOMADOS, totalTomados);
    }
}
