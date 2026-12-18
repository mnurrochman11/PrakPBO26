package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;

public class Buku {

    private int idbuku;
    private Kategori kategori;
    private String judul;
    private String penerbit;
    private String penulis;

    private static final String SELECT
            = "SELECT b.idbuku, b.judul, b.penerbit, b.penulis, "
            + "k.idkategori, k.nama, k.keterangan "
            + "FROM buku b "
            + "JOIN kategori k ON b.idkategori = k.idkategori ";

    public Buku() {
    }

    public Buku(Kategori kategori, String judul, String penerbit, String penulis) {
        this.kategori = kategori;
        this.judul = judul;
        this.penerbit = penerbit;
        this.penulis = penulis;
    }

    public int getIdbuku() {
        return idbuku;
    }

    public void setIdbuku(int idbuku) {
        this.idbuku = idbuku;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    private Buku fromRow(ResultSet rs) throws SQLException {
        Kategori k = new Kategori(
                rs.getString("nama"),
                rs.getString("keterangan")
        );

        k.setIdkategori(rs.getInt("idkategori"));

        Buku b = new Buku(
                k,
                rs.getString("judul"),
                rs.getString("penerbit"),
                rs.getString("penulis")
        );

        b.idbuku = rs.getInt("idbuku");

        return b;
    }

    public Buku getById(int id) {
        String sql = SELECT + "WHERE b.idbuku = ?";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca buku", e);
        }

        return new Buku();
    }

    public ArrayList<Buku> getAll() {
        ArrayList<Buku> list = new ArrayList<>();

        String sql = SELECT + "ORDER BY b.idbuku";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(fromRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca daftar buku", e);
        }

        return list;
    }

    public ArrayList<Buku> search(String keyword) {
        ArrayList<Buku> list = new ArrayList<>();

        String sql = SELECT
                + "WHERE b.judul ILIKE ? "
                + "OR b.penerbit ILIKE ? "
                + "OR b.penulis ILIKE ? "
                + "ORDER BY b.idbuku";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String cari = "%" + keyword.trim() + "%";

            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(fromRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari data buku", e);
        }

        return list;
    }

    public void save() {
        if (idbuku == 0) {
            String sql = "INSERT INTO buku "
                    + "(idkategori, judul, penerbit, penulis) "
                    + "VALUES (?, ?, ?, ?)";

            try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, kategori.getIdkategori());
                ps.setString(2, judul);
                ps.setString(3, penerbit);
                ps.setString(4, penulis);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idbuku = rs.getInt(1);
                    }
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal menyimpan buku", e);
            }

        } else {
            String sql = "UPDATE buku SET idkategori = ?, judul = ?, "
                    + "penerbit = ?, penulis = ? WHERE idbuku = ?";

            try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, kategori.getIdkategori());
                ps.setString(2, judul);
                ps.setString(3, penerbit);
                ps.setString(4, penulis);
                ps.setInt(5, idbuku);

                ps.executeUpdate();

            } catch (SQLException e) {
                throw new RuntimeException("Gagal menyimpan buku", e);
            }
        }
    }

    public void delete() {
        String sql = "DELETE FROM buku WHERE idbuku = ?";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idbuku);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus buku", e);
        }
    }

}
