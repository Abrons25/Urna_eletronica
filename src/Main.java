import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Urna urna = new Urna();

        urna.cadastrarCandidato(new Candidato("Nirton Afonso", 12, "Partido dos Algoritmos (PA)"));
        urna.cadastrarCandidato(new Candidato("Taijara", 45, "Partido Petrobras (PP)"));
        urna.cadastrarCandidato(new Candidato("Vanessa Naacimento", 77, "Partido de Fisica (PF)"));
        urna.cadastrarCandidato(new Candidato("Jaison Santos", 51, "Partido Heineken (PH)"));
        urna.cadastrarCandidato(new Candidato("Lucas Ferreira", 66, "Partido dos Circuitos Eletricos (PCE)"));

        urna.cadastrarEleitor(new Eleitor("João Silva", "111"));
        urna.cadastrarEleitor(new Eleitor("Maria Souza", "222"));
        urna.cadastrarEleitor(new Eleitor("Carlos Oliveira", "333"));

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n==================================");
            System.out.println("     SISTEMA ELEITORAL - URNA     ");
            System.out.println("==================================");
            System.out.println("1 - Entrar na cabine pra votar");
            System.out.println("2 - Cadastrar novo Eleitor");
            System.out.println("3 - Cadastrar novo Candidato");
            System.out.println("4 - Emitir Boletim de Urna (Apuração)");
            System.out.println("0 - Encerrar Urna");
            System.out.print("Escolha uma opção: ");

            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    System.out.println("\n--- IDENTIFICAÇÃO DO ELEITOR ---");
                    System.out.print("Digite seu Título de Eleitor (ex: 111, 222 ou 333): ");
                    String titulo = scanner.nextLine();

                    Eleitor eleitor = urna.buscarEleitor(titulo);

                    if (eleitor == null) {
                        System.out.println("ERRO: Título não encontrado! Cadastre-se na opção 2.");
                    } else if (eleitor.isJaVotou()) {
                        System.out.println("ATENÇÃO: O eleitor " + eleitor.getNome() + " já votou nesta eleição!");
                    } else {
                        System.out.println("\nBem-vindo(a), " + eleitor.getNome() + "!");
                        System.out.println("Opções de voto: Digite o número do candidato (ex: 12, 45, 77) ou 0 para VOTO EM BRANCO.");
                        System.out.print("Digite seu voto: ");
                        int numeroVoto = scanner.nextInt();
                        scanner.nextLine();

                        if (numeroVoto == 0) {
                            System.out.println(">> Você está votando em BRANCO.");
                        } else {
                            Candidato cand = urna.buscarCandidato(numeroVoto);
                            if (cand != null) {
                                System.out.println(">> Candidato: " + cand.getNome() + " | Partido: " + cand.getPartido());
                            } else {
                                System.out.println(">> Número inexistente. Seu voto será NULO.");
                            }
                        }

                        System.out.print("Confirma o voto? (S/N): ");
                        String confirma = scanner.nextLine();

                        if (confirma.equalsIgnoreCase("S")) {
                            urna.votar(titulo, numeroVoto);
                            System.out.println("PILILILILI! (Som da urna) - Voto computado com sucesso!");
                        } else {
                            System.out.println("Voto cancelado. Volte ao menu para tentar novamente.");
                        }
                    }
                    break;

                case 2:
                    System.out.println("\n--- CADASTRO DE ELEITOR ---");
                    System.out.print("Nome completo: ");
                    String nomeEleitor = scanner.nextLine();
                    System.out.print("Número do Título: ");
                    String novoTitulo = scanner.nextLine();

                    urna.cadastrarEleitor(new Eleitor(nomeEleitor, novoTitulo));
                    System.out.println("Eleitor cadastrado com sucesso!");
                    break;

                case 3:
                    System.out.println("\n--- CADASTRO DE CANDIDATO ---");
                    System.out.print("Nome do candidato: ");
                    String nomeCand = scanner.nextLine();
                    System.out.print("Número do candidato (ex: 50): ");
                    int numCand = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Partido: ");
                    String partido = scanner.nextLine();

                    urna.cadastrarCandidato(new Candidato(nomeCand, numCand, partido));
                    System.out.println("Candidato cadastrado com sucesso!");
                    break;

                case 4:
                    urna.emitirBoletimDeUrna();
                    break;

                case 0:
                    System.out.println("Encerrando a urna eletrônica...");
                    break;

                default:
                    System.out.println("Opção inválida! Tente novamente.");
            }
        }

        scanner.close();
    }
}