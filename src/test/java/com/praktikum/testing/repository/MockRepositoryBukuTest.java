package com.praktikum.testing.repository;

import com.praktikum.testing.model.Buku;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class untuk MockRepositoryBuku
 * TUJUAN PEMBELAJARAN:
 * - Memahami cara menggunakan mock manual
 * - Melihat bagaimana mock bekerja secara internal
 * - Membandingkan behavior mock manual dengan real implementation
 */
@DisplayName("Test Mock Repository Buku - Manual Mock Implementation")
class MockRepositoryBukuTest {

    private MockRepositoryBuku mockRepository;
    private Buku buku1;
    private Buku buku2;
    private Buku buku3;

    @BeforeEach
    void setUp() {
        mockRepository = new MockRepositoryBuku();
        buku1 = new Buku("1234567890", "Pemrograman Java", "John Doe", 5, 150000.0);
        buku2 = new Buku("0987654321", "Algoritma dan Struktur Data", "Jane Smith", 3, 120000.0);
        buku3 = new Buku("1111111111", "Java Advanced", "John Doe", 4, 180000.0);
    }

    @Test
    @DisplayName("Simpan buku baru - harus berhasil")
    void testSimpanBukuBaru() {
        boolean hasil = mockRepository.simpan(buku1);
        assertTrue(hasil);
        assertEquals(1, mockRepository.ukuran());
        assertTrue(mockRepository.mengandung("1234567890"));
    }

    @Test
    @DisplayName("Simpan buku null - harus gagal")
    void testSimpanBukuNull() {
        boolean hasil = mockRepository.simpan(null);
        assertFalse(hasil);
        assertEquals(0, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Simpan buku dengan ISBN null - harus gagal")
    void testSimpanDenganIsbnNull() {
        Buku invalid = new Buku(null, "Judul", "Pengarang", 1, 10000.0);
        boolean hasil = mockRepository.simpan(invalid);
        assertFalse(hasil);
    }

    @Test
    @DisplayName("Simpan buku duplikat - harus overwrite")
    void testSimpanBukuDuplikat() {
        mockRepository.simpan(buku1);
        Buku updated = new Buku("1234567890", "Java Programming Updated", "John Updated", 10, 200000.0);
        boolean hasil = mockRepository.simpan(updated);
        assertTrue(hasil);
        assertEquals(1, mockRepository.ukuran());
        Optional<Buku> result = mockRepository.cariByIsbn("1234567890");
        assertTrue(result.isPresent());
        assertEquals("Java Programming Updated", result.get().getJudul());
    }

    @Test
    @DisplayName("Cari buku by ISBN - ditemukan")
    void testCariByIsbnBukuDitemukan() {
        mockRepository.simpan(buku2);
        Optional<Buku> hasil = mockRepository.cariByIsbn("0987654321");
        assertTrue(hasil.isPresent());
        assertEquals("Jane Smith", hasil.get().getPengarang());
    }

    @Test
    @DisplayName("Cari buku by ISBN - tidak ditemukan")
    void testCariByIsbnBukuTidakDitemukan() {
        Optional<Buku> hasil = mockRepository.cariByIsbn("9999999999");
        assertFalse(hasil.isPresent());
    }

    @Test
    @DisplayName("Cari buku by judul - case insensitive")
    void testCariByJudulCaseInsensitive() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku3);

        List<Buku> hasil = mockRepository.cariByJudul("java");
        assertEquals(2, hasil.size());
    }

    @Test
    @DisplayName("Cari buku by judul partial match")
    void testCariByJudulPartialMatch() {
        mockRepository.simpan(buku2);
        List<Buku> hasil = mockRepository.cariByJudul("Algoritma");
        assertEquals(1, hasil.size());
        assertEquals("Algoritma dan Struktur Data", hasil.get(0).getJudul());
    }

    @Test
    @DisplayName("Cari buku by pengarang")
    void testCariByPengarang() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku3);
        List<Buku> hasil = mockRepository.cariByPengarang("John Doe");
        assertEquals(2, hasil.size());
    }

    @Test
    @DisplayName("Hapus buku yang ada - berhasil")
    void testHapusBukuYangAda() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.hapus("1234567890");
        assertTrue(hasil);
        assertEquals(0, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Hapus buku yang tidak ada - gagal")
    void testHapusBukuYangTidakAda() {
        boolean hasil = mockRepository.hapus("9999999999");
        assertFalse(hasil);
    }

    @Test
    @DisplayName("Update jumlah tersedia - valid update")
    void testUpdateJumlahTersediaValid() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 3);
        assertTrue(hasil);
        Optional<Buku> updated = mockRepository.cariByIsbn("1234567890");
        assertTrue(updated.isPresent());
        assertEquals(3, updated.get().getJumlahTersedia());
    }

    @Test
    @DisplayName("Update jumlah tersedia - melebihi total harus gagal")
    void testUpdateJumlahTersediaMelebihiTotal() {
        mockRepository.simpan(buku1);
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 10);
        assertFalse(hasil);
    }

    @Test
    @DisplayName("Cari semua buku - repository kosong")
    void testCariSemuaRepositoryKosong() {
        List<Buku> hasil = mockRepository.cariSemua();
        assertTrue(hasil.isEmpty());
    }

    @Test
    @DisplayName("Cari semua buku - repository berisi")
    void testCariSemuaRepositoryBerisi() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        List<Buku> hasil = mockRepository.cariSemua();
        assertEquals(2, hasil.size());
    }

    @Test
    @DisplayName("Bersihkan repository")
    void testBersihkanRepository() {
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        mockRepository.bersihkan();
        assertEquals(0, mockRepository.ukuran());
    }

    @Test
    @DisplayName("Integration test - simulasi flow peminjaman")
    void testIntegrationFlowPeminjaman() {
        mockRepository.simpan(buku1);

        // cek awal
        Optional<Buku> bukuAwal = mockRepository.cariByIsbn("1234567890");
        assertTrue(bukuAwal.isPresent());
        assertEquals(5, bukuAwal.get().getJumlahTersedia());

        // pinjam buku
        boolean updateBerhasil = mockRepository.updateJumlahTersedia("1234567890", 4);
        assertTrue(updateBerhasil);

        // cek setelah pinjam
        Optional<Buku> bukuSetelahPinjam = mockRepository.cariByIsbn("1234567890");
        assertEquals(4, bukuSetelahPinjam.get().getJumlahTersedia());

        // kembalikan buku
        updateBerhasil = mockRepository.updateJumlahTersedia("1234567890", 5);
        assertTrue(updateBerhasil);

        // cek setelah kembali
        Optional<Buku> bukuSetelahKembali = mockRepository.cariByIsbn("1234567890");
        assertEquals(5, bukuSetelahKembali.get().getJumlahTersedia());
    }
}
