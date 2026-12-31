package com.renstek.sudoku;

/** Deneme kaydı yazar: tür zorluk boş (sonda boş kalacak hücre sayısı; -1 hiç oynanmamış) */
public class Kayit {
    public static void main(String[] a) {
        int k = Integer.parseInt(a[0]), left = Integer.parseInt(a[2]);
        Maker m = new Maker(k, Integer.parseInt(a[1]), 3);
        Game g = new Game(m.grid, Integer.parseInt(a[1]), m.givens, m.solution);
        int open = 0;
        for (int i = 0; i < g.val.length; i++) if (g.val[i] == 0) open++;
        for (int i = 0; i < g.val.length && left >= 0 && open > left; i++) if (g.val[i] == 0) { g.enter(i, m.solution[i], false, true); open--; }
        g.time = 83000;
        System.out.print(g.save());
    }
}
