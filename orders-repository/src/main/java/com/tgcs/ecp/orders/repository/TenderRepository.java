package com.tgcs.ecp.orders.repository;

import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.util.Optional;

public interface TenderRepository
{
  Optional<Tender> findById(TenderId tenderId);

  Tender save(Tender tender);
}
