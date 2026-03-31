package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Pago;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.IPagoService;
import edu.pe.cibertec.infracciones.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private IPagoService pagoService;

    @Test
    void testProcesarPago_conRecargo_sinDescuento() {
        Long multaId = 1L;

        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setMonto(500.00);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setFechaEmision(LocalDate.now().minusDays(12));
        multa.setFechaVencimiento(LocalDate.now().minusDays(2));

        when(multaRepository.findById(multaId))
                .thenReturn(Optional.of(multa));

        pagoService.procesarPago(multaId);

        ArgumentCaptor<Pago> pagoCaptor = ArgumentCaptor.forClass(Pago.class);

        verify(pagoRepository, times(1)).save(pagoCaptor.capture());

        Pago pagoCapturado = pagoCaptor.getValue();

        assertEquals(75.00, pagoCapturado.getRecargo());
        assertEquals(0.00, pagoCapturado.getDescuentoAplicado());
        assertEquals(575.00, pagoCapturado.getMontoPagado());
    }
}