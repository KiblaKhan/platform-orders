package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.mapper.TenderMapper;
import com.tgcs.ecp.orders.model.TenderDto;
import com.tgcs.ecp.orders.repository.TenderRepository;

import java.util.Objects;
import java.util.Optional;

public class DummyTenderRepositoryImpl implements TenderRepository
{

  private final SpringDataTenderRepository repository;
  private final TenderMapper mapper;

  public DummyTenderRepositoryImpl(SpringDataTenderRepository repository, TenderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Optional<Tender> findById(TenderId tenderId)
  {
    return repository
            .findById(Objects.requireNonNull(tenderId).getValue())
            .map(mapper::convertToEntity);
  }

  @Override
  public Tender save(Tender tender)
  {
    TenderDto tenderDto = mapper.convertToDto(Objects.requireNonNull(tender));

    return mapper.convertToEntity(repository.save(tenderDto));
  }
}
