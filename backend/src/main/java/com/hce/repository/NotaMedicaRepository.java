package com.hce.repository;

import com.hce.entity.NotaMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotaMedicaRepository extends JpaRepository<NotaMedica, Long> {

    List<NotaMedica> findByExpedienteId(Long expedienteId);

    /** Búsqueda SSE por blind index de nombre de paciente */
    @Query("SELECT n FROM NotaMedica n WHERE n.indiceNombre = :token")
    List<NotaMedica> findByIndiceNombre(@Param("token") String token);

    /** Búsqueda SSE por blind index de código CIE-10 */
    @Query("SELECT n FROM NotaMedica n WHERE n.indiceCie10 = :token")
    List<NotaMedica> findByIndiceCie10(@Param("token") String token);

    /** Búsqueda SSE por blind index de tipo de nota */
    @Query("SELECT n FROM NotaMedica n WHERE n.indiceTipoNota = :token")
    List<NotaMedica> findByIndiceTipoNota(@Param("token") String token);
}
