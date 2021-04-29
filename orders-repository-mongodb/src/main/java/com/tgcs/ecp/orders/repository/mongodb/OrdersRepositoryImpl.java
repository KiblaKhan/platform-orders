package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class OrdersRepositoryImpl implements OrdersRepository {
  private static final Logger logger = LoggerFactory.getLogger(OrdersRepositoryImpl.class);

  private final SpringDataOrdersRepository repository;
  private OrderMapper mapper;

  public OrdersRepositoryImpl(SpringDataOrdersRepository repository) {
    this.repository = repository;
    // TODO: need to add the mapper
  }

  @Override
  public OrderId generateId() {
    // TODO: what id strategy do we want to use? This just makes a string from a mongo object id.
    return new OrderId(new ObjectId().toString());
  }

  @Override
  public Optional<Order> findById(OrderId id) {
    if (isValidOrderId(id)) {
      return repository.findById(id.getValue()).map(mapper::convertToEntity);
    }
    else {
      return Optional.empty();
    }
  }

  @Override
  public void deleteById(OrderId id) {
    if (isValidOrderId(id)) {
      repository.deleteById(id.getValue());
    }
  }

  @Override
  public Order save(Order order) {
    if (order == null) {
      return null;
    }

    var dto = mapper.convertToDto(order);
    return mapper.convertToEntity(repository.save(dto));
  }

  private boolean isValidOrderId(OrderId orderId) {
    if (orderId == null) {
      return false;
    }
    return orderId.hasValue();
  }
}

// TODO: remove this once the mapper is available.
interface OrderMapper {
  com.tgcs.ecp.orders.model.Order convertToDto(Order entity);

  Order convertToEntity(com.tgcs.ecp.orders.model.Order dto);
}
