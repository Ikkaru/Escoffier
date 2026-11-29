package com.kelompok1.escoffier;

import java.io.Serializable;

/** One ingredient and its amount as written in a recipe. */
public record KomposisiResep(String namaBahan, String jumlah, String satuan) implements Serializable {
    private static final long serialVersionUID = 1L;
}
