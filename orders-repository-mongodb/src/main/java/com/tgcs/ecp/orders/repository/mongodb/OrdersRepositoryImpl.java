package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
  // TODO: Remove this from interface in framework, as per story B-61659 (https://www6.v1host.com/ToshibaGCS/story.mvc/Summary?oidToken=Story%3A875871)
  public OrderId generateId()
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Optional<Order> findById(OrderId id)
  {
    return repository.findById(Objects.requireNonNull(id).getValue()).map(mapper::convertToEntity);
  }

  @Override
  public void deleteById(OrderId id)
  {
    if (isValidOrderId(id))
    {
      repository.deleteById(id.getValue());
    }
  }

  @Override
  public Order save(Order order)
  {
    if (order == null)
    {
      return null;
    }

    var dto = mapper.convertToDto(order);
    return mapper.convertToEntity(repository.save(dto));
  }

  private boolean isValidOrderId(OrderId orderId)
  {
    if (orderId == null)
    {
      return false;
    }
    return orderId.hasValue();
  }
}
