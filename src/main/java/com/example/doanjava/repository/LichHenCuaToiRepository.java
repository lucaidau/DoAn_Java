package com.example.doanjava.repository;

import com.example.doanjava.entity.LichHen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDate;

public interface LichHenCuaToiRepository extends JpaRepository<LichHen, Long> {
    List<LichHen> findByBenhNhan_IdOrderByNgayKhamAscKhungGioKhamAsc(Long benhNhanId);

    @Modifying
    @Query("update LichHen l set l.trangThai = 'DA_HUY' " +
            "where l.id = :id and l.benhNhan.id = :benhNhanId " +
            "and l.trangThai = 'CHO_XAC_NHAN'")
    int huyNeuDangChoDuyet(@Param("id") Long id, @Param("benhNhanId") Long benhNhanId);

    @Modifying
    @Query("update LichHen l set l.lichLamViec = :lichLamViec, l.ngayKham = :ngayKham, " +
            "l.khungGioKham = :khungGioKham, l.trieuChungBenh = :trieuChung " +
            "where l.id = :id and l.benhNhan.id = :benhNhanId " +
            "and l.trangThai = 'CHO_XAC_NHAN'")
    int capNhatNeuDangChoDuyet(@Param("id") Long id,
                               @Param("benhNhanId") Long benhNhanId,
                               @Param("lichLamViec") com.example.doanjava.entity.LichLamViec lichLamViec,
                               @Param("ngayKham") LocalDate ngayKham,
                               @Param("khungGioKham") String khungGioKham,
                               @Param("trieuChung") String trieuChung);
}
