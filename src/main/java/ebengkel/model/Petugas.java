package ebengkel.model;

// [OOP: Class, Encapsulation] Akun kasir/admin, dipetakan ke tabel petugas.
/** Petugas bengkel yang login dan mencatat servis. */
public class Petugas {
    private int idPetugas;
    private String username;
    private String password;
    private String nama;

    /**
     * [OOP: Constructor Overloading] Versi kosong dan versi lengkap.
     */
    public Petugas() {
    }

    public Petugas(int idPetugas, String username, String password, String nama) {
        this.idPetugas = idPetugas;
        setUsername(username);
        setPassword(password);
        setNama(nama);
    }

    /**
     * [OOP: Getter/Setter] Setter teks menolak nilai kosong.
     */
    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public String getUsername() {
        return username;
    }

    public final void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public final void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama petugas wajib diisi.");
        }
        this.nama = nama.trim();
    }
}
