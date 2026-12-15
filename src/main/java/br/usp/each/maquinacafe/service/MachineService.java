package br.usp.each.maquinacafe.service;

import br.usp.each.maquinacafe.dto.Requests;
import br.usp.each.maquinacafe.exception.ApiException;
import br.usp.each.maquinacafe.model.*;
import br.usp.each.maquinacafe.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MachineService {
 private static final Set<BigDecimal> ACCEPTED=Set.of(new BigDecimal("0.50"),new BigDecimal("1.00"),new BigDecimal("2.00"),new BigDecimal("5.00"),new BigDecimal("10.00"),new BigDecimal("20.00"));
 private final ProductRepository products; private final InventoryRepository inventory; private final MachineStateRepository states; private final OrderRepository orders;
 @Value("${operator.username}") private String operatorUser; @Value("${operator.password}") private String operatorPassword; @Value("${operator.token}") private String operatorToken;
 public MachineService(ProductRepository p,InventoryRepository i,MachineStateRepository s,OrderRepository o){products=p;inventory=i;states=s;orders=o;}
 @Transactional public void initialize(){if(products.count()==0){products.saveAll(List.of(new Product(1L,"Café expresso",new BigDecimal("4.00"),40,8,0,0,5),new Product(2L,"Café longo",new BigDecimal("4.50"),120,8,0,0,8),new Product(3L,"Café com leite",new BigDecimal("6.00"),40,8,150,0,10),new Product(4L,"Cappuccino",new BigDecimal("6.50"),40,8,100,5,12),new Product(5L,"Chocolate quente",new BigDecimal("7.00"),50,0,120,30,12)));}
  if(inventory.count()==0) inventory.saveAll(List.of(new InventoryItem(Ingredient.AGUA,2000,2000,400),new InventoryItem(Ingredient.CAFE,500,500,100),new InventoryItem(Ingredient.LEITE,1000,1000,200),new InventoryItem(Ingredient.CHOCOLATE,400,400,80),new InventoryItem(Ingredient.ACUCAR,300,300,60),new InventoryItem(Ingredient.COPOS,50,50,10)));
  if(!states.existsById(1L)) states.save(new MachineState());
 }
 private MachineState locked(){return states.lockState().orElseThrow();}
 private ApiException error(HttpStatus s,String c,String m){return new ApiException(s,c,m);}
 private void refresh(MachineState state){LocalDateTime now=LocalDateTime.now(); orders.findAll().stream().filter(o->o.isExpired(now)).forEach(o->{o.complete(now);state.addCompleted();orders.save(o);});
  if(state.getStatus()==MachineStatus.PREPARANDO && orders.findAll().stream().noneMatch(o->o.getStatus()==OrderStatus.EM_PREPARO)) state.setStatus(state.getCompletedSinceCleaning()>=30?MachineStatus.AGUARDANDO_LIMPEZA:MachineStatus.PRONTA);
  if(state.getCompletedSinceCleaning()>=30 && state.getStatus()==MachineStatus.PRONTA)state.setStatus(MachineStatus.AGUARDANDO_LIMPEZA);
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> menu(){return products.findAll().stream().map(p->Map.<String,Object>of("id",p.getId(),"nome",p.getName(),"preco",p.getPrice(),"tempoPreparo",p.getPreparationSeconds(),"disponivel",available(p,0))).toList();}
 private boolean available(Product p,int sugar){Map<Ingredient,Integer> need=needs(p,sugar);return need.entrySet().stream().allMatch(e->inventory.findById(e.getKey()).map(i->i.getQuantity()>=e.getValue()).orElse(false));}
 private Map<Ingredient,Integer> needs(Product p,int sugar){Map<Ingredient,Integer> n=new EnumMap<>(Ingredient.class);n.put(Ingredient.AGUA,p.getWaterMl());n.put(Ingredient.CAFE,p.getCoffeeG());n.put(Ingredient.LEITE,p.getMilkMl());n.put(Ingredient.CHOCOLATE,p.getChocolateG());n.put(Ingredient.ACUCAR,sugar*5);n.put(Ingredient.COPOS,1);return n;}
 @Transactional public Map<String,Object> status(){MachineState s=locked();refresh(s);return Map.of("estado",s.getStatus(),"credito",s.getCredit(),"preparosDesdeLimpeza",s.getCompletedSinceCleaning());}
 @Transactional public Map<String,Object> addCredit(BigDecimal amount){MachineState s=locked();refresh(s);if(ACCEPTED.stream().noneMatch(value -> value.compareTo(amount)==0))throw error(HttpStatus.BAD_REQUEST,"VALOR_NAO_ACEITO","Valor de crédito não aceito.");BigDecimal next=s.getCredit().add(amount);if(next.compareTo(new BigDecimal("50.00"))>0)throw error(HttpStatus.BAD_REQUEST,"LIMITE_CREDITO","Crédito acumulado não pode passar de R$ 50,00.");s.setCredit(next);return Map.of("credito",next);}
 @Transactional public Map<String,Object> change(Long productId,int sugar){MachineState s=locked();refresh(s);if(s.getStatus()!=MachineStatus.PRONTA)throw error(HttpStatus.SERVICE_UNAVAILABLE,"MAQUINA_INDISPONIVEL","Máquina não está pronta.");Product p=products.findById(productId).orElseThrow(()->error(HttpStatus.NOT_FOUND,"BEBIDA_INEXISTENTE","Bebida inexistente."));if(sugar<0||sugar>3)throw error(HttpStatus.BAD_REQUEST,"DADOS_INVALIDOS","Açúcar deve estar entre 0 e 3.");if(s.getCredit().compareTo(p.getPrice())<0)throw error(HttpStatus.PAYMENT_REQUIRED,"CREDITO_INSUFICIENTE","Crédito insuficiente para o pedido.");Map<Ingredient,Integer> n=needs(p,sugar);for(var e:n.entrySet())if(inventory.findById(e.getKey()).orElseThrow().getQuantity()<e.getValue())throw error(HttpStatus.CONFLICT,"ESTOQUE_INSUFICIENTE","Estoque insuficiente: "+e.getKey());for(var e:n.entrySet())inventory.findById(e.getKey()).orElseThrow().remove(e.getValue());s.setCredit(s.getCredit().subtract(p.getPrice()));CoffeeOrder o=orders.save(new CoffeeOrder(p,sugar,p.getPrice(),LocalDateTime.now()));s.setStatus(MachineStatus.PREPARANDO);return Map.of("id",o.getId(),"produto",p.getName(),"acucar",sugar,"status",o.getStatus(),"preco",p.getPrice(),"creditoRestante",s.getCredit(),"previsaoTermino",o.getExpectedFinish());}
 @Transactional public Map<String,Object> getOrder(Long id){MachineState s=locked();refresh(s);CoffeeOrder o=orders.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"PEDIDO_INEXISTENTE","Pedido inexistente."));return Map.of("id",o.getId(),"produto",o.getProduct().getName(),"status",o.getStatus(),"previsaoTermino",o.getExpectedFinish());}
 @Transactional public Map<String,Object> cancel(Long id){MachineState s=locked();refresh(s);CoffeeOrder o=orders.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"PEDIDO_INEXISTENTE","Pedido inexistente."));if(o.getStatus()!=OrderStatus.EM_PREPARO)throw error(HttpStatus.CONFLICT,"PEDIDO_NAO_CANCELAVEL","Somente pedidos em preparo podem ser cancelados.");o.cancel();s.setCredit(s.getCredit().add(o.getChargedPrice()));s.setStatus(s.getCompletedSinceCleaning()>=30?MachineStatus.AGUARDANDO_LIMPEZA:MachineStatus.PRONTA);return Map.of("id",id,"status",o.getStatus(),"credito",s.getCredit());}
 @Transactional public Map<String,Object> refund(){MachineState s=locked();BigDecimal value=s.getCredit();s.setCredit(BigDecimal.ZERO);return Map.of("valorDevolvido",value,"credito",BigDecimal.ZERO);}
 @Transactional(readOnly=true) public List<Map<String,Object>> stock(){return inventory.findAll().stream().map(i->Map.<String,Object>of("item",i.getIngredient(),"atual",i.getQuantity(),"capacidade",i.getCapacity(),"nivelBaixo",i.isLow())).toList();}
 @Transactional public void refill(Ingredient ingredient,int amount){MachineState s=locked();if(s.getStatus()!=MachineStatus.MANUTENCAO)throw error(HttpStatus.CONFLICT,"FORA_MANUTENCAO","Reabastecimento permitido apenas em manutenção.");InventoryItem i=inventory.findById(ingredient).orElseThrow();i.refill(amount);}
 @Transactional public void price(Long id,BigDecimal price){
  if(price==null||price.compareTo(BigDecimal.ZERO)<=0)throw error(HttpStatus.BAD_REQUEST,"PRECO_INVALIDO","O preço deve ser maior que zero.");
  Product p=products.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"BEBIDA_INEXISTENTE","Bebida inexistente."));p.setPrice(price);
 }
 @Transactional public Map<String,Object> maintenance(boolean enter){MachineState s=locked();refresh(s);if(enter){if(s.getStatus()!=MachineStatus.PRONTA&&s.getStatus()!=MachineStatus.AGUARDANDO_LIMPEZA)throw error(HttpStatus.CONFLICT,"ESTADO_INVALIDO","Não é possível entrar em manutenção neste estado.");s.setStatus(MachineStatus.MANUTENCAO);}else{if(s.getStatus()!=MachineStatus.MANUTENCAO)throw error(HttpStatus.CONFLICT,"NAO_EM_MANUTENCAO","Máquina não está em manutenção.");s.setStatus(s.getCompletedSinceCleaning()>=30?MachineStatus.AGUARDANDO_LIMPEZA:MachineStatus.PRONTA);}return Map.of("estado",s.getStatus());}
 @Transactional public void clean(){MachineState s=locked();if(s.getStatus()!=MachineStatus.MANUTENCAO)throw error(HttpStatus.CONFLICT,"FORA_MANUTENCAO","Limpeza permitida apenas em manutenção.");s.clean();}
 public Map<String,Object> login(String user,String pass){if(!operatorUser.equals(user)||!operatorPassword.equals(pass))throw error(HttpStatus.UNAUTHORIZED,"NAO_AUTORIZADO","Usuário ou senha inválidos.");return Map.of("token",operatorToken,"tipo","Bearer");}
 @Transactional(readOnly=true) public Map<String,Object> report(LocalDateTime start,LocalDateTime end){if(end.isBefore(start))throw error(HttpStatus.BAD_REQUEST,"PERIODO_INVALIDO","Data final anterior à inicial.");List<CoffeeOrder> sold=orders.findByCreatedAtBetweenAndStatus(start,end,OrderStatus.CONCLUIDO);Map<String,Map<String,Object>> by=new LinkedHashMap<>();for(CoffeeOrder o:sold){String name=o.getProduct().getName();Map<String,Object> row=by.computeIfAbsent(name,k->new LinkedHashMap<>(Map.of("quantidade",0,"faturamento",BigDecimal.ZERO)));row.put("quantidade",(int)row.get("quantidade")+1);row.put("faturamento",((BigDecimal)row.get("faturamento")).add(o.getChargedPrice()));}BigDecimal total=sold.stream().map(CoffeeOrder::getChargedPrice).reduce(BigDecimal.ZERO,BigDecimal::add);return Map.of("quantidadeVendida",sold.size(),"faturamentoTotal",total,"porBebida",by);}
}
