package com.duoc.msresumenes.model;


@Entity
@Table(name = "ticket")   // la tabla NUEVA en Oracle
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)   // un ticket por número de resumen
    private Long numeroResumen;

    private String usuarioId;
    private String nombreCliente;
    private String emailCliente;
    private String nombreEvento;
    private LocalDate fechaEvento;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal precioTotal;
    private LocalDateTime fechaCompra;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;   // cuándo se sacó de la cola
}