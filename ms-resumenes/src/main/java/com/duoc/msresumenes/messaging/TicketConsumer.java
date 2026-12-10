package com.duoc.msresumenes.messaging;

@Component
@RequiredArgsConstructor
public class TicketConsumer {

    private static final Logger log = LoggerFactory.getLogger(TicketConsumer.class);

    private final RabbitTemplate rabbitTemplate;
    private final TicketService ticketService;

    // Saca los mensajes de la cola 1 de a uno hasta que quede vacía
    public int procesarCola() {
        int guardados = 0;
        TicketMensaje ticket;
        while ((ticket = rabbitTemplate.receiveAndConvert(RabbitMQConfig.COLA_BOLETA,
                new ParameterizedTypeReference<TicketMensaje>() {})) != null) {
            try {
                ticketService.guardar(ticket);
                guardados++;
            } catch (Exception e) {
                log.error("No se pudo guardar el ticket {}", ticket, e);              // el log
                rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_ERROR,
                        new TicketErrorMensaje(e.getMessage(), ticket, LocalDateTime.now()));   // cola 2
            }
        }
        return guardados;
    }
}
