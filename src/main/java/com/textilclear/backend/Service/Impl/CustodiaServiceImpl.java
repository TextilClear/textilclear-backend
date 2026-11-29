package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.CustodiaResponseDto;
import com.textilclear.backend.Entity.TransaccionCustodiaEntity;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.TransaccionCustodiaRepository;
import com.textilclear.backend.Service.CustodiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustodiaServiceImpl implements CustodiaService {

    private final TransaccionCustodiaRepository custodiaRepository;

    @Override
    @Transactional(readOnly = true)
    public CustodiaResponseDto obtenerPorPedido(String idPedido) {
        TransaccionCustodiaEntity entity = custodiaRepository.findByPedido_Id(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro transaccion en custodia para el pedido: " + idPedido));
        return convertirADto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustodiaResponseDto> listarTodas() {
        return custodiaRepository.findAll().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    private CustodiaResponseDto convertirADto(TransaccionCustodiaEntity entity) {
        return CustodiaResponseDto.builder()
                .id(entity.getId())
                .idPedido(entity.getPedido().getId())
                .montoRetenido(entity.getMontoRetenido())
                .estado(entity.getEstado())
                .referenciaPasarela(entity.getReferenciaPasarela())
                .fechaLiberacion(entity.getFechaLiberacion())
                .build();
    }
}
