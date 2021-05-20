package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.valueobjects.Tender;

public interface TenderService
{
  Tender getTender(String tenderId);
}
