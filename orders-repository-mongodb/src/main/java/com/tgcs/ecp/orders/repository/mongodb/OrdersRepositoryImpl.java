package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;

public class OrdersRepositoryImpl implements OrdersRepository
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersRepositoryImpl.class);

  private final SpringDataOrdersRepository repository;
  private final OrderMapper mapper;

  public OrdersRepositoryImpl(SpringDataOrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Optional<Order> findById(OrderId id)
  {
    return repository.findById(Objects.requireNonNull(id).getValue()).map(mapper::convertToEntity);
  }

  @Override
  public void deleteById(OrderId id)
  {
    repository.deleteById(Objects.requireNonNull(id).getValue());
  }

  @Override
  public Order save(Order order)
  {
    if (order == null)
    {
      return null;
    }

    var savedOrder = findById(order.getId());
    if (savedOrder.isPresent())
    {
      if (savedOrder.get().getMetadata().getEntityVersion() == order.getMetadata().getEntityVersion())
      {
        order.getMetadata().incrementVersion();
      }
      else
      {
        String error = "Idempotency error, order is at a different version";
        logger.error(error);
        throw new RuntimeException(error);
      }
    }

    var dto = mapper.convertToDto(order);
    return mapper.convertToEntity(repository.save(dto));
  }
}
