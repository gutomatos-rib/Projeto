package Projeto;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import Projeto.Pizza.TamanhoPizza;

public class Pizzaria {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Cliente> listaClientes = new ArrayList<>();
        List<Pedido> listaPedidos = new ArrayList<>();

        boolean continuar = true;
        while (continuar) {
            System.out.println();
            System.out.println("Escolha uma opção: ");
            System.out.println("1 - Fazer um novo pedido");
            System.out.println("2 - Alterar um pedido");
            System.out.println("3 - Adicionar um cliente");
            System.out.println("4 - Gerar relatório de vendas");
            System.out.println("5 - Gerar lista de clientes");
            System.out.println("9 - Sair");

            System.out.print("Opção: ");
            int opcao = scanner.nextInt();
            scanner.nextLine();
            System.out.println();

            switch (opcao) {
                case 1:
                    fazerPedido(scanner, listaPedidos, listaClientes);
                    break;
                case 2:
                    alterarPedido(scanner, listaPedidos, listaClientes);
                    break;
                case 3:
                    listaClientes.add(adicionarCliente(scanner)); 
                    System.out.println("Cliente adicionado com sucesso!");
                    break;
                case 4:
                    gerarRelatorio(listaPedidos);
                    break;
                case 5:
                    gerarListaClientes(listaClientes);
                    break;
                case 9:
                    System.out.println("Até amanha...");
                    continuar = false;
                    scanner.close();
                    break;
                default:
                    break;
            }
        }
    
    }

    private static void fazerPedido(Scanner scanner, List<Pedido> listaPedidos, List<Cliente> listaClientes) {
        List<Pizza> pizzas = new ArrayList<>();
        System.out.println("FAZER PEDIDO");

        int x = 1;
        System.out.println("Selecione um cliente: ");
        for (Cliente cliente : listaClientes) {
            System.out.println(x+" - "+cliente.getNome());
            x++;
        }
        System.out.print("Opção: ");
        int cliente = scanner.nextInt();
        scanner.nextLine();

        boolean continuar = true;
        while (continuar) {
            x = 1;
            System.out.println("Qual o tamanho da pizza? ");
            System.out.println("Selecione um tamanho: ");
            for (TamanhoPizza tamanhos : Pizza.TamanhoPizza.values()) {
                System.out.println(x+" - "+tamanhos);
                x++;
            }
            System.out.print("Opção: ");
            int tamanho = scanner.nextInt();
            scanner.nextLine();

            int quantiSabores = 0;
            while (quantiSabores < 1 || quantiSabores > 4) {
                System.out.println("Digite a quantidade de sabores: 1 - 4 ");
                System.out.print("Opção: ");
                quantiSabores = scanner.nextInt();
                scanner.nextLine();
            }

            Cardapio cardapio = new Cardapio();
            List<String> saboresList = new ArrayList<>();
            List<String> saboresSelect = new ArrayList<>();

            for (int i = 0; i < quantiSabores; i++) {
                System.out.println("Selecione um sabor: ");

                x = 1;
                for (String sabor : cardapio.getCardapio().keySet()) {
                    saboresList.add(sabor);
                    System.out.println(x+" - "+sabor);
                    x++;
                }
                System.out.print("Opção: ");
                int opcao = scanner.nextInt();
                scanner.nextLine();
                saboresSelect.add(saboresList.get(opcao-1));
            }

            Pizza pizza = new Pizza(saboresSelect, cardapio.getPrecoJusto(saboresSelect), TamanhoPizza.getByIndex(tamanho-1));
            pizzas.add(pizza);

            System.out.println("Pizza cadastrada com sucesso!");
            System.out.println();
            System.out.println("Deseja cadastrar mais uma pizza no pedido?");
            System.out.print("1 - Sim, 2 - Não: ");
            int opcao = scanner.nextInt();
            scanner.nextLine();

            if(opcao != 1){
                continuar = false;
            }
        }
        System.out.print("Digite a distância em km para entrega: ");
        double distancia = scanner.nextDouble();
        scanner.nextLine();
        double frete = calcularFrete(distancia, pizzas.size());
        double totalPedido = somarPizzas(pizzas) + frete;
        System.out.println("Frete calculado: R$" + frete);
        Pedido pedido = new Pedido(listaPedidos.size() + 1, listaClientes.get(cliente - 1), pizzas, totalPedido);
        listaPedidos.add(pedido);
    }

    private static double somarPizzas(List<Pizza> pizzas) {
        double valorTotal = 0;
        for (Pizza pizza : pizzas) {
            valorTotal += pizza.getPreco();
        }
        return valorTotal;
    }

    private static double calcularFrete(double distanciaKm, int quantidadePizzas) {
        double taxaBase = 5.0; 
        double porKm = 1.5; 
        double porPizza = 2.0; 
        if (distanciaKm < 0) distanciaKm = 0;
        if (quantidadePizzas < 0) quantidadePizzas = 0;
        return taxaBase + (porKm * distanciaKm) + (porPizza * quantidadePizzas);
    }

    private static void alterarPedido(Scanner scanner, List<Pedido> listaPedidos, List<Cliente> listaClientes) {
        if (listaPedidos.isEmpty()) {
            System.out.println("Não há pedidos cadastrados.");
            return;
        }

        System.out.print("Digite o nome do cliente para buscar: ");
        String nomeBusca = scanner.nextLine();

        List<Pedido> pedidosEncontrados = new ArrayList<>();
        for (Pedido pedido : listaPedidos) {
            if (pedido.getCliente().getNome().equalsIgnoreCase(nomeBusca)) {
                pedidosEncontrados.add(pedido);
            }
        }

        if (pedidosEncontrados.isEmpty()) {
            System.out.println("Nenhum pedido encontrado para esse cliente.");
            return;
        }

        System.out.println("Pedidos encontrados:");
        int i = 1;
        for (Pedido p : pedidosEncontrados) {
            System.out.println(i + " - Pedido ID: " + p.getId() + " | Total: R$" + p.getValorTotal());
            i++;
        }

        System.out.print("Escolha um pedido pelo número: ");
        int escolha = scanner.nextInt();
        scanner.nextLine();

        Pedido pedidoSelecionado = pedidosEncontrados.get(escolha - 1);
        Cardapio cardapio = new Cardapio();

        boolean sair = false;
        while (!sair) {
            System.out.println();
            System.out.println("1 - Adicionar pizza");
            System.out.println("2 - Remover pizza");
            System.out.println("3 - Alterar sabores de uma pizza");
            System.out.println("4 - Alterar tamanho de uma pizza");
            System.out.println("5 - Voltar");
            System.out.print("Opção: ");
            int opc = scanner.nextInt();
            scanner.nextLine();

            switch (opc) {
                case 1: { 
                    int x = 1;
                    System.out.println("Qual o tamanho da pizza? ");
                    System.out.println("Selecione um tamanho: ");
                    for (TamanhoPizza tamanhos : Pizza.TamanhoPizza.values()) {
                        System.out.println(x + " - " + tamanhos);
                        x++;
                    }
                    System.out.print("Opção: ");
                    int tamanho = scanner.nextInt();
                    scanner.nextLine();

                    int quantiSabores = 0;
                    while (quantiSabores < 1 || quantiSabores > 4) {
                        System.out.println("Digite a quantidade de sabores: 1 - 4 ");
                        System.out.print("Opção: ");
                        quantiSabores = scanner.nextInt();
                        scanner.nextLine();
                    }

                    List<String> saboresList = new ArrayList<>();
                    List<String> saboresSelect = new ArrayList<>();
                    for (int j = 0; j < quantiSabores; j++) {
                        System.out.println("Selecione um sabor: ");

                        int y = 1;
                        saboresList.clear();
                        for (String sabor : cardapio.getCardapio().keySet()) {
                            saboresList.add(sabor);
                            System.out.println(y + " - " + sabor);
                            y++;
                        }
                        System.out.print("Opção: ");
                        int opSabor = scanner.nextInt();
                        scanner.nextLine();
                        saboresSelect.add(saboresList.get(opSabor - 1));
                    }

                    Pizza novaPizza = new Pizza(saboresSelect, cardapio.getPrecoJusto(saboresSelect), TamanhoPizza.getByIndex(tamanho - 1));
                    pedidoSelecionado.getPizzas().add(novaPizza);
                    System.out.println("Pizza adicionada ao pedido.");
                    break;
                }
                case 2: { 
                    List<Pizza> pizzas = pedidoSelecionado.getPizzas();
                    if (pizzas.isEmpty()) {
                        System.out.println("Não há pizzas neste pedido.");
                        break;
                    }
                    System.out.println("Pizzas no pedido:");
                    int y = 1;
                    for (Pizza p : pizzas) {
                        System.out.println(y + " - " + p.getSabores() + " | R$" + p.getPreco());
                        y++;
                    }
                    System.out.print("Escolha a pizza a remover: ");
                    int rem = scanner.nextInt();
                    scanner.nextLine();
                    pizzas.remove(rem - 1);
                    System.out.println("Pizza removida.");
                    break;
                }
                case 3: { 
                    List<Pizza> pizzas = pedidoSelecionado.getPizzas();
                    if (pizzas.isEmpty()) {
                        System.out.println("Não há pizzas para alterar neste pedido.");
                        break;
                    }
                    System.out.println("Escolha a pizza para alterar sabores:");
                    int y = 1;
                    for (Pizza p : pizzas) {
                        System.out.println(y + " - " + p.getSabores() + " | R$" + p.getPreco());
                        y++;
                    }
                    System.out.print("Opção: ");
                    int idx = scanner.nextInt();
                    scanner.nextLine();
                    Pizza pizzaAlterar = pizzas.get(idx - 1);

                    int quantiSabores = 0;
                    while (quantiSabores < 1 || quantiSabores > 4) {
                        System.out.println("Digite a nova quantidade de sabores: 1 - 4 ");
                        System.out.print("Opção: ");
                        quantiSabores = scanner.nextInt();
                        scanner.nextLine();
                    }

                    List<String> saboresList = new ArrayList<>();
                    List<String> saboresSelect = new ArrayList<>();
                    for (int j = 0; j < quantiSabores; j++) {
                        System.out.println("Selecione um sabor: ");

                        int z = 1;
                        saboresList.clear();
                        for (String sabor : cardapio.getCardapio().keySet()) {
                            saboresList.add(sabor);
                            System.out.println(z + " - " + sabor);
                            z++;
                        }
                        System.out.print("Opção: ");
                        int opSabor = scanner.nextInt();
                        scanner.nextLine();
                        saboresSelect.add(saboresList.get(opSabor - 1));
                    }
                    pizzaAlterar.setSabores(saboresSelect);
                    pizzaAlterar.setPreco(cardapio.getPrecoJusto(saboresSelect));
                    System.out.println("Sabores atualizados.");
                    break;
                }
                case 4: { 
                    List<Pizza> pizzas = pedidoSelecionado.getPizzas();
                    if (pizzas.isEmpty()) {
                        System.out.println("Não há pizzas para alterar neste pedido.");
                        break;
                    }
                    System.out.println("Escolha a pizza para alterar tamanho:");
                    int y = 1;
                    for (Pizza p : pizzas) {
                        System.out.println(y + " - " + p.getSabores() + " | " + p.getTamanho());
                        y++;
                    }
                    System.out.print("Opção: ");
                    int idxT = scanner.nextInt();
                    scanner.nextLine();
                    Pizza pizzaT = pizzas.get(idxT - 1);

                    int a = 1;
                    System.out.println("Selecione um tamanho: ");
                    for (TamanhoPizza tamanhos : Pizza.TamanhoPizza.values()) {
                        System.out.println(a + " - " + tamanhos);
                        a++;
                    }
                    System.out.print("Opção: ");
                    int novoTam = scanner.nextInt();
                    scanner.nextLine();
                    pizzaT.setTamanho(TamanhoPizza.getByIndex(novoTam - 1));
                    pizzaT.setPreco(cardapio.getPrecoJusto(pizzaT.getSabores()));
                    System.out.println("Tamanho atualizado.");
                    break;
                }
                case 5:
                    sair = true;
                    break;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }

            pedidoSelecionado.setValorTotal(somarPizzas(pedidoSelecionado.getPizzas()));
            System.out.println("Valor total do pedido: R$" + pedidoSelecionado.getValorTotal());
        }
    }

    private static Cliente adicionarCliente(Scanner scanner) {
        System.out.println("ADICIONAR CLIENTE");
        System.out.println();
        System.out.print("Digite o nome do cliente: ");
        String nome = scanner.nextLine();
        System.out.println();
        System.out.print("Digite o endereço do cliente: ");
        String endereco = scanner.nextLine();
        System.out.println();
        System.out.print("Digite o telefone do cliente: ");
        String telefone = scanner.nextLine();
        System.out.println();
        System.out.print("Digite o email do cliente: ");
        String email = scanner.nextLine();
        System.out.println();

        Cliente cliente = new Cliente(nome, endereco, telefone, email);
        return cliente;
    }

    private static void gerarRelatorio(List<Pedido> listaPedidos) {
        if (listaPedidos == null || listaPedidos.isEmpty()) {
            System.out.println("Não há pedidos para gerar relatório.");
            return;
        }

        double faturamentoTotal = 0.0;
        Map<String, Integer> contadorSabores = new HashMap<>();
        Map<String, Integer> coocorrencias = new HashMap<>();

        for (Pedido pedido : listaPedidos) {
            faturamentoTotal += pedido.getValorTotal();
            List<Pizza> pizzas = pedido.getPizzas();
            for (Pizza pizza : pizzas) {
                List<String> sabores = pizza.getSabores();
                for (String s : sabores) {
                    contadorSabores.put(s, contadorSabores.getOrDefault(s, 0) + 1);
                }
                for (int i = 0; i < sabores.size(); i++) {
                    for (int j = i + 1; j < sabores.size(); j++) {
                        String a = sabores.get(i);
                        String b = sabores.get(j);
                        String key = a.compareTo(b) <= 0 ? a + "||" + b : b + "||" + a;
                        coocorrencias.put(key, coocorrencias.getOrDefault(key, 0) + 1);
                    }
                }
            }
        }

        System.out.println("===== RELATÓRIO DE VENDAS =====");
        System.out.println("Faturamento total: R$" + faturamentoTotal);
        System.out.println();

        List<Map.Entry<String, Integer>> saboresOrdenados = new ArrayList<>(contadorSabores.entrySet());
        saboresOrdenados.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        System.out.println("Sabores mais pedidos:");
        int top = Math.min(5, saboresOrdenados.size());
        for (int i = 0; i < top; i++) {
            Map.Entry<String, Integer> e = saboresOrdenados.get(i);
            System.out.println((i + 1) + " - " + e.getKey() + " (" + e.getValue() + ")");
        }
        System.out.println();

        System.out.println("Ligações entre os sabores mais pedidos na mesma pizza:");
        for (int i = 0; i < top; i++) {
            for (int j = i + 1; j < top; j++) {
                String f1 = saboresOrdenados.get(i).getKey();
                String f2 = saboresOrdenados.get(j).getKey();
                String key = f1.compareTo(f2) <= 0 ? f1 + "||" + f2 : f2 + "||" + f1;
                int ocorr = coocorrencias.getOrDefault(key, 0);
                System.out.println(f1 + " <-> " + f2 + " : " + ocorr);
            }
        }
        System.out.println();

        System.out.println("Grafo de co-ocorrências (sabor -> [sabor(count), ...]):");
        Map<String, Map<String, Integer>> adj = new HashMap<>();
        for (Map.Entry<String, Integer> entry : coocorrencias.entrySet()) {
            String[] parts = entry.getKey().split("\\|\\|");
            if (parts.length != 2) continue;
            String a = parts[0];
            String b = parts[1];
            adj.computeIfAbsent(a, k -> new HashMap<>()).put(b, entry.getValue());
            adj.computeIfAbsent(b, k -> new HashMap<>()).put(a, entry.getValue());
        }

        List<String> saboresTodos = new ArrayList<>(contadorSabores.keySet());
        Collections.sort(saboresTodos);
        for (String sabor : saboresTodos) {
            System.out.print(sabor + " -> ");
            Map<String, Integer> viz = adj.getOrDefault(sabor, Collections.emptyMap());
            List<Map.Entry<String, Integer>> vizList = new ArrayList<>(viz.entrySet());
            vizList.sort((v1, v2) -> v2.getValue().compareTo(v1.getValue()));
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> v : vizList) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(v.getKey()).append("(").append(v.getValue()).append(")");
            }
            System.out.println(sb.toString());
        }

        System.out.println("===== FIM DO RELATÓRIO =====");
    }

    private static void gerarListaClientes(List<Cliente> listaClientes) {
        int x = 1;
        if (listaClientes.isEmpty()) {
            System.out.println("Lista de clientes esta vazia");
        } else {
            for (Cliente cliente : listaClientes) {
                System.out.println("Cliente "+x);
                System.out.println(cliente.getNome());
                System.out.println(cliente.getEndereco());
                System.out.println(cliente.getTelefone());
                System.out.println(cliente.getEmail());
                System.out.println();
                x++;
            }
        }
    }
}