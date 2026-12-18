package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Objects;

public class Kategori {

    private int idkategori;
    private String nama;
    private String keterangan;

    public Kategori() {
    }

    public Kategori(String nama, String keterangan) {
        this.nama = nama;
        this.keterangan = keterangan;
    }

    public Kategori(int idkategori, String nama, String keterangan) {
        this.idkategori = idkategori;
        this.nama = nama;
        this.keterangan = keterangan;
    }

    public int getIdkategori() {
        return idkategori;
    }

    public void setIdkategori(int idkategori) {
        this.idkategori = idkategori;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return nama;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Kategori)) {
            return false;
        }

        Kategori other = (Kategori) obj;
        return idkategori == other.idkategori;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idkategori);
    }

    public ArrayList<Kategori> getAll() {
        ArrayList<Kategori> list = new ArrayList<>();

        String sql = "SELECT * FROM kategori ORDER BY idkategori";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Kategori(
                        rs.getInt("idkategori"),
                        rs.getString("nama"),
                        rs.getString("keterangan")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca kategori", e);
        }

        return list;
    }

    public Kategori getById(int id) {
        String sql = "SELECT idkategori, nama, keterangan "
                + "FROM kategori WHERE idkategori = ?";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Kategori(
                            rs.getInt("idkategori"),
                            rs.getString("nama"),
                            rs.getString("keterangan")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca kategori", e);
        }

        return new Kategori();
    }

    public ArrayList<Kategori> search(String keyword) {
        ArrayList<Kategori> list = new ArrayList<>();

        String sql = "SELECT idkategori, nama, keterangan FROM kategori "
                + "WHERE nama ILIKE ? OR keterangan ILIKE ? "
                + "ORDER BY idkategori";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String like = "%" + keyword.trim() + "%";

            ps.setString(1, like);
            ps.setString(2, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Kategori(
                            rs.getInt("idkategori"),
                            rs.getString("nama"),
                            rs.getString("keterangan")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kategori", e);
        }

        return list;
    }

    public void save() {
        try (Connection con = DBHelper.getConnection()) {
            if (idkategori == 0) {
                String sql = "INSERT INTO kategori (nama, keterangan) VALUES (?, ?)";

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, nama);
                    ps.setString(2, keterangan);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idkategori = keys.getInt(1);
                        }
                    }
                }
            } else {
                String sql = "UPDATE kategori SET nama = ?, keterangan = ? "
                        + "WHERE idkategori = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, nama);
                    ps.setString(2, keterangan);
                    ps.setInt(3, idkategori);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan kategori", e);
        }
    }

    public void delete() {
        String sql = "DELETE FROM kategori WHERE idkategori = ?";

        try (Connection con = DBHelper.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idkategori);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus kategori", e);
        }
    }

}
