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
public class Veiculos4{
	private static int k = 10;

	//desempate
	private static int comparar(Veiculo a, Veiculo b){
		int resp;

		if(a.getCo2() < b.getCo2()){
			resp = -1;
		}else if(a.getCo2() > b.getCo2()){
			resp = 1;
		}else{
			resp = a.getTransmissao().compareTo(b.getTransmissao());
		}

		return resp;
	}

	//troca os dois de posicao
	private static void trocar(Veiculo[] v, int i, int j){
		Veiculo tmp = v[i];
		v[i] = v[j];
		v[j] = tmp;
	}

	//sobe o elemnto pra posicao certa
	private static void construir(Veiculo[] array, int tam){
		for(int i = tam; i > 1 && comparar(array[i], array[i / 2]) > 0; i /= 2){
			trocar(array, i, i / 2);
		}
	}

	//indice do maior filho
	private static int getMaiorFilho(Veiculo[] array, int i, int tam){
		int filho;

		if(2 * i == tam || comparar(array[2 * i], array[2 * i + 1]) >= 0){
			filho = 2 * i;
		}else{
			filho = 2 * i + 1;
		}

		return filho;
	}

	//desce ate a posicao certa
	private static void reconstruir(Veiculo[] array, int tam){
		int i = 1;

		while(i <= (tam / 2)){
			int filho = getMaiorFilho(array, i, tam);

			if(comparar(array[i], array[filho]) < 0){
				trocar(array, i, filho);
				i = filho;
			}else{
				i = tam;
			}
		}
	}

	//ordenando ate os k num
	private static void heapsortParcial(Veiculo[] v, int n){
		Veiculo[] array = new Veiculo[n + 1];
		for(int i = 0; i < n; i++){
			array[i + 1] = v[i];
		}

		int tamK = (k < n) ? k : n;

		for(int tam = 2; tam <= tamK; tam++){
			construir(array, tam);
		}

		for(int i = tamK + 1; i <= n; i++){
			if(comparar(array[i], array[1]) < 0){
				trocar(array, i, 1);
				reconstruir(array, tamK);
			}
		}

		int tam = tamK;
		while(tam > 1){
			trocar(array, 1, tam--);
			reconstruir(array, tam);
		}

		for(int i = 0; i < n; i++){
			v[i] = array[i + 1];
		}
	}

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

		Veiculo[] selecionados = new Veiculo[veiculos.length];
		int qtd = 0;

		int id = sc.nextInt();
		while(id != -1){
			selecionados[qtd++] = buscar(veiculos, id);
			id = sc.nextInt();
		}

		//chamando ordenacao
		heapsortParcial(selecionados, qtd);

		int limite = (k < qtd) ? k : qtd;

		//mostrar
		for(int i = 0; i < limite; i++){
			System.out.println(selecionados[i].format());
		}

		sc.close();
	}
}
