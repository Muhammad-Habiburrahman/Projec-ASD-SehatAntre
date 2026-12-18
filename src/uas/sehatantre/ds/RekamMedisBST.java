package uas.sehatantre.ds;

import uas.sehatantre.model.Pasien;

/**
 * Implementasi Binary Search Tree (BST) dari nol untuk rekam medis pasien
 * berdasarkan Nomor Rekam Medis (noRm) (P14) serta method rekursif statistik umur (P09).
 */
public class RekamMedisBST {

    private static class Node {
        Pasien data;
        Node left;
        Node right;

        Node(Pasien data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private Node root;
    private int size;

    public RekamMedisBST() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Menyisipkan data pasien ke dalam BST berdasarkan noRm.
     *
     * @return false jika pasien null, noRm kosong, atau noRm sudah terdaftar
     */
    public boolean insert(Pasien pasien) {
        if (pasien == null || pasien.getNoRm() == null || pasien.getNoRm().isBlank()) {
            return false;
        }
        if (search(pasien.getNoRm()) != null) {
            return false;
        }
        root = insertRekursif(root, pasien);
        size++;
        return true;
    }

    private Node insertRekursif(Node node, Pasien pasien) {
        if (node == null) {
            return new Node(pasien);
        }
        int cmp = pasien.getNoRm().compareToIgnoreCase(node.data.getNoRm());
        if (cmp < 0) {
            node.left = insertRekursif(node.left, pasien);
        } else if (cmp > 0) {
            node.right = insertRekursif(node.right, pasien);
        }
        return node;
    }

    /**
     * Mencari data pasien berdasarkan Nomor Rekam Medis.
     */
    public Pasien search(String noRm) {
        if (noRm == null || noRm.isBlank()) {
            return null;
        }
        return searchRekursif(root, noRm.trim());
    }

    private Pasien searchRekursif(Node node, String noRm) {
        if (node == null) {
            return null;
        }
        int cmp = noRm.compareToIgnoreCase(node.data.getNoRm());
        if (cmp == 0) {
            return node.data;
        } else if (cmp < 0) {
            return searchRekursif(node.left, noRm);
        } else {
            return searchRekursif(node.right, noRm);
        }
    }

    /**
     * Menampilkan seluruh pasien secara terurut menaik (Inorder: Left - Root - Right).
     */
    public void inorder() {
        if (root == null) {
            System.out.println("  [Info] Data rekam medis masih kosong.");
            return;
        }
        System.out.println("  Rekam Medis Pasien - Traversal INORDER (" + size + " pasien):");
        System.out.println("  --------------------------------------------------------------------------------");
        inorderRekursif(root);
        System.out.println("  --------------------------------------------------------------------------------");
    }

    private void inorderRekursif(Node node) {
        if (node == null) {
            return;
        }
        inorderRekursif(node.left);
        System.out.println("  " + node.data);
        inorderRekursif(node.right);
    }

    /**
     * Menampilkan seluruh pasien dengan traversal Preorder (Root - Left - Right).
     */
    public void preorder() {
        if (root == null) {
            System.out.println("  [Info] Data rekam medis masih kosong.");
            return;
        }
        System.out.println("  Rekam Medis Pasien - Traversal PREORDER (" + size + " pasien):");
        System.out.println("  --------------------------------------------------------------------------------");
        preorderRekursif(root);
        System.out.println("  --------------------------------------------------------------------------------");
    }

    private void preorderRekursif(Node node) {
        if (node == null) {
            return;
        }
        System.out.println("  " + node.data);
        preorderRekursif(node.left);
        preorderRekursif(node.right);
    }

    /**
     * Menampilkan seluruh pasien dengan traversal Postorder (Left - Right - Root).
     */
    public void postorder() {
        if (root == null) {
            System.out.println("  [Info] Data rekam medis masih kosong.");
            return;
        }
        System.out.println("  Rekam Medis Pasien - Traversal POSTORDER (" + size + " pasien):");
        System.out.println("  --------------------------------------------------------------------------------");
        postorderRekursif(root);
        System.out.println("  --------------------------------------------------------------------------------");
    }

    private void postorderRekursif(Node node) {
        if (node == null) {
            return;
        }
        postorderRekursif(node.left);
        postorderRekursif(node.right);
        System.out.println("  " + node.data);
    }

    /**
     * Mengambil pasien dengan Nomor Rekam Medis terkecil.
     */
    public Pasien getMin() {
        if (root == null) {
            return null;
        }
        Node curr = root;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr.data;
    }

    /**
     * Mengambil pasien dengan Nomor Rekam Medis terbesar.
     */
    public Pasien getMax() {
        if (root == null) {
            return null;
        }
        Node curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.data;
    }

    /**
     * P09 (Rekursi): Menghitung jumlah pasien pada rentang umur [minUmur, maxUmur] secara rekursif.
     */
    public int hitungPasienKelompokUmur(int minUmur, int maxUmur) {
        if (minUmur > maxUmur) {
            return 0;
        }
        return hitungKelompokUmurRekursif(root, minUmur, maxUmur);
    }

    private int hitungKelompokUmurRekursif(Node node, int minUmur, int maxUmur) {
        // Base case: node kosong
        if (node == null) {
            return 0;
        }
        int umur = node.data.getUmur();
        int cocok = (umur >= minUmur && umur <= maxUmur) ? 1 : 0;
        return cocok
                + hitungKelompokUmurRekursif(node.left, minUmur, maxUmur)
                + hitungKelompokUmurRekursif(node.right, minUmur, maxUmur);
    }

    /**
     * Mengembalikan seluruh data pasien secara terurut (Inorder) dalam array untuk ekspor CSV.
     */
    public Pasien[] toInorderArray() {
        Pasien[] hasil = new Pasien[size];
        int[] index = {0};
        isiInorderArray(root, hasil, index);
        return hasil;
    }

    private void isiInorderArray(Node node, Pasien[] hasil, int[] index) {
        if (node == null) {
            return;
        }
        isiInorderArray(node.left, hasil, index);
        hasil[index[0]++] = node.data;
        isiInorderArray(node.right, hasil, index);
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }
}
