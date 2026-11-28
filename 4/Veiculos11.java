import java.util.Scanner;

class Data{
	private int ano;
	private int mes;
	private int dia;

	public Data(int ano, int mes, int dia){
		this.ano = ano;
		this.mes = mes;
		this.dia = dia;
	}

	public static Data parseData(String s){
		Scanner sc = new Scanner(s);
		sc.useDelimiter("-");
		int ano = sc.nextInt();
		int mes = sc.nextInt();
		int dia = sc.nextInt();
		sc.close();
		return new Data(ano, mes, dia);
	}

	public String format(){
		return String.format("%02d/%02d/%04d", dia, mes, ano);
	}
}

class Veiculo{
	private int id;
	private String marca;
	private String modelo;
	private int ano;
	private String categoria;
	private String[] combustivel;
	private int cilindros;
	private double cilindrada;
	private String transmissao;
	private String tracao;
	private double consumoCidade;
	private double consumoEstrada;
	private double co2;
	private boolean turbo;
	private Data dataRegistro;

	public Veiculo(int id, String marca, String modelo, int ano, String categoria,
			String[] combustivel, int cilindros, double cilindrada,
			String transmissao, String tracao,
			double consumoCidade, double consumoEstrada, double co2,
			boolean turbo, Data dataRegistro){

		this.id = id;
		this.marca = marca;
		this.modelo = modelo;
		this.ano = ano;
		this.categoria = categoria;
		this.combustivel = combustivel;
		this.cilindros = cilindros;
		this.cilindrada = cilindrada;
		this.transmissao = transmissao;
		this.tracao = tracao;
		this.consumoCidade = consumoCidade;
		this.consumoEstrada = consumoEstrada;
		this.co2 = co2;
		this.turbo = turbo;
		this.dataRegistro = dataRegistro;
	}

	public int getId(){
		return id;
	}
	public String getMarca(){
		return marca;
	}
	public String getModelo(){
		return modelo;
	}
	public int getAno(){
		return ano;
	}
	public String getCategoria(){
		return categoria;
	}
	public String[] getCombustivel(){
		return combustivel;
	}
	public int getCilindros(){
		return cilindros;
	}
	public double getCilindrada(){
		return cilindrada;
	}
	public String getTransmissao(){
		return transmissao;
	}
	public String getTracao(){
		return tracao;
	}
	public double getConsumoCidade(){
		return consumoCidade;
	}
	public double getConsumoEstrada(){
		return consumoEstrada;
	}
	public double getCo2(){
		return co2;
	}
	public boolean getTurbo(){
		return turbo;
	}
	public Data getDataRegistro(){
		return dataRegistro;
	}

	private static String[] separarCombustivel(String combustiveis){
		Scanner sc = new Scanner(combustiveis);
		sc.useDelimiter(";");

		String[] lista = new String[5];
		int i = 0;
		while(sc.hasNext()){
			lista[i++] = sc.next();
		}

		sc.close();
		return lista;
	}
	public static Veiculo parseVeiculo(String s){
		Scanner sc = new Scanner(s);
		sc.useDelimiter(",");
		sc.useLocale(java.util.Locale.US);
		int id = sc.nextInt();
		String marca = sc.next();
		String modelo = sc.next();
		int ano = sc.nextInt();
		String categoria = sc.next();
		String[] combustivel = separarCombustivel(sc.next());
		int cilindros = sc.nextInt();
		double cilindrada = sc.nextDouble();
		String transmissao = sc.next();
		String tracao = sc.next();
		double consumoCidade = sc.nextDouble();
		double consumoEstrada = sc.nextDouble();
		double co2 = sc.nextDouble();
		boolean turbo = (sc.next().charAt(0) == 't');

		Data dataRegistro = Data.parseData(sc.next());
		sc.close();
		return new Veiculo(id, marca, modelo, ano, categoria, combustivel,
				cilindros, cilindrada, transmissao, tracao,
				consumoCidade, consumoEstrada, co2, turbo, dataRegistro);
	}

	public String format(){
		String combustiveis = "";
		for(int i = 0; i < combustivel.length && combustivel[i] != null; i++){
			combustiveis += combustivel[i];
			if(i < combustivel.length - 1 && combustivel[i+1] != null){
				combustiveis += ",";
			}
		}

		return "[" + id + " ## " + marca + " ## " + modelo + " ## " + ano + " ## " + categoria
			+ " ## [" + combustiveis + "] ## " + cilindros + " ## " + cilindrada
			+ " ## " + transmissao + " ## " + tracao + " ## " + String.format("%.2f", consumoCidade)
			+ " ## " + String.format("%.2f", consumoEstrada) + " ## " + co2 + " ## " + turbo
			+ " ## " + dataRegistro.format() + "]";
	}
}
class LeitorCsv{
	public static Veiculo[] ler(String caminhoArquivo){
		int total = contarLinhas(caminhoArquivo);
		Veiculo[] veiculos = new Veiculo[total];

		try{
			Scanner sc = new Scanner(new java.io.File(caminhoArquivo));
			if(sc.hasNextLine()) sc.nextLine();
			int i = 0;
			while(sc.hasNextLine()){
				veiculos[i++] = Veiculo.parseVeiculo(sc.nextLine());
			}

			sc.close();
		}catch(Exception e){
			System.out.println("Erro ao ler arquivo");
		}

		return veiculos;
	}
	private static int contarLinhas(String caminhoArquivo){
		int total = 0;

		try{
			Scanner sc = new Scanner(new java.io.File(caminhoArquivo));
			if(sc.hasNextLine()) sc.nextLine();
			while(sc.hasNextLine()){
				sc.nextLine();
				total++;
			}

			sc.close();
		}catch(Exception e){
			System.out.println("Erro ao ler arquivo");
		}

		return total;
	}
}
class Celula {
	public Veiculo elemento;
	public Celula prox;

	Celula(Veiculo elemento){
		this.elemento = elemento;
		this.prox = null;
	}
}

class Lista {
	private Celula primeiro;
	private Celula ultimo;

	public Lista(){
		primeiro = new Celula(null);
		ultimo = primeiro;
	}

	//insere um veiculo na primeira posicao da lista
	public void inserirInicio(Veiculo elemento){
		Celula tmp = new Celula(elemento);
		tmp.prox = primeiro.prox;
		primeiro.prox = tmp;

		if(primeiro == ultimo){
			ultimo = tmp;
		}

		tmp = null;
	}

	//retorna o veiculo com o modelo ou null
	public Veiculo pesquisar(String modelo){
		Veiculo resp = null;
		Celula i = primeiro.prox;

		while(i != null && resp == null){
			if(i.elemento.getModelo().equals(modelo)){
				resp = i.elemento;
			}
			i = i.prox;
		}

		return resp;
	}
}

class HashIndiretoLista{
	private Lista[] tabela;
	private int tamanho;

	public HashIndiretoLista(){
		this(31);
	}

	public HashIndiretoLista(int tamanho){
		this.tamanho = tamanho;
		tabela = new Lista[tamanho];

		for(int i = 0; i < tamanho; i++){
			tabela[i] = new Lista();
		}
	}

	public int h(String modelo){
		int soma = 0;

		for(int i = 0; i < modelo.length(); i++){
			soma += modelo.charAt(i);
		}

		return soma % tamanho;
	}

	//insere o veiculo na lista da posicao da hash
	public void inserirInicio(Veiculo veiculo){
		int pos = h(veiculo.getModelo());
		tabela[pos].inserirInicio(veiculo);
	}

	//retorna o veiculo com o modelo ou null
	public Veiculo pesquisar(String modelo){
		int pos = h(modelo);
		return tabela[pos].pesquisar(modelo);
	}
}

public class Veiculos11{
	private static Veiculo buscar(Veiculo[] veiculos, int id){
		int i = 0;
		boolean achou = false;
		Veiculo resp = null;

		//busca no csv pelo id
		while(i < veiculos.length && !achou){
			if(veiculos[i].getId() == id){
				resp = veiculos[i];
				achou = true;
			}
			i++;
		}

		return resp;
	}

	public static void main(String[] args){
		Scanner sc = new Scanner(System.in);

		Veiculo[] veiculos = LeitorCsv.ler("/tmp/veiculos.csv");

		HashIndiretoLista hash = new HashIndiretoLista();

		int id = sc.nextInt();
		while(id != -1){
			//inserindo na hash
			hash.inserirInicio(buscar(veiculos, id));
			id = sc.nextInt();
		}

		sc.nextLine();

		boolean fim = false;
		while(!fim){
			String chave = sc.nextLine();

			if(chave.equals("FIM")){
				fim = true;
			}else{
				//pesquisando na hash
				Veiculo v = hash.pesquisar(chave);

				//mostrar
				if(v == null){
					System.out.println(-1);
				}else{
					System.out.println(hash.h(chave) + " " + v.format());
				}
			}
		}

		sc.close();
	}
}
