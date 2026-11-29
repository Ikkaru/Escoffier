package com.kelompok1.escoffier;

import java.io.Serializable;

/** One procedure step in a recipe. */
public record LangkahResep(String judul, String instruksi) implements Serializable {
    private static final long serialVersionUID = 1L;
}
