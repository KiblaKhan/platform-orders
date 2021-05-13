package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.model.TenderDto;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface SpringDataTenderRepository extends PagingAndSortingRepository<TenderDto, String>, QueryByExampleExecutor<TenderDto>
{
}
