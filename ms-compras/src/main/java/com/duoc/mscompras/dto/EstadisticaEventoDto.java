package com.duoc.mscompras.dto;

public record EstadisticaEventoDto(
    String nombreEvento, 
    Long totalVentas, 
    Long entradasReservadas) {}