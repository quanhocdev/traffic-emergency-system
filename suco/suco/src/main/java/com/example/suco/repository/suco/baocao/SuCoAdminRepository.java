
package com.example.suco.repository.suco.baocao;

import com.example.suco.model.BaoCaoSuCo;
import com.example.suco.model.enums.TrangThaiXuLy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SuCoAdminRepository extends JpaRepository<BaoCaoSuCo, Long> {

    // Lấy sự cố theo trạng thái
    @Query("""
                SELECT DISTINCT b FROM BaoCaoSuCo b
                LEFT JOIN FETCH b.loaiSuCo
                LEFT JOIN FETCH b.reporter
                LEFT JOIN FETCH b.truSoTiepNhan
                WHERE b.trangThaiXuLy = :status
                ORDER BY b.id DESC
            """)
    List<BaoCaoSuCo> findByStatus(
            @Param("status") TrangThaiXuLy status);

    // Lấy tất cả sự cố cho Admin
    @Query("""
                SELECT DISTINCT b FROM BaoCaoSuCo b
                LEFT JOIN FETCH b.loaiSuCo
                LEFT JOIN FETCH b.reporter
                LEFT JOIN FETCH b.truSoTiepNhan
                ORDER BY b.id DESC
            """)
    List<BaoCaoSuCo> findAllForAdminDashboard();

    // Lấy các sự cố đủ điều kiện để kiểm tra tuyến đường
    @Query("""
                SELECT b FROM BaoCaoSuCo b
                LEFT JOIN FETCH b.loaiSuCo
                WHERE b.trangThaiXuLy = :status
                  AND b.banKinhAnhHuong IS NOT NULL
                  AND b.banKinhAnhHuong >= 0
                  AND b.kinhDo IS NOT NULL
                  AND b.viDo IS NOT NULL
            """)
    List<BaoCaoSuCo> findIncidentsForRouteCheck(
            @Param("status") TrangThaiXuLy status);

    default List<BaoCaoSuCo> findNewAssigned() {
        return findByStatus(TrangThaiXuLy.DA_TIEP_NHAN);
    }

    default List<BaoCaoSuCo> findPending() {
        return findByStatus(TrangThaiXuLy.DANG_DI_CHUYEN);
    }

    default List<BaoCaoSuCo> findActive() {
        return findByStatus(TrangThaiXuLy.DANG_XU_LY);
    }

    default List<BaoCaoSuCo> findHistory() {
        return findByStatus(TrangThaiXuLy.HOAN_THANH);
    }

    default List<BaoCaoSuCo> findCancel() {
        return findByStatus(TrangThaiXuLy.HUY_BO);
    }

    List<BaoCaoSuCo> findByReporterUid(String uid);

    Optional<BaoCaoSuCo> findByIdAndReporterUid(Long id, String uid);
}
