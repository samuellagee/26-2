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
class No {
	public Veiculo elemento;
	public No esq, dir;
	public int nivel;

	public No(Veiculo elemento){
		this(elemento, null, null, 1);
	}

	public No(Veiculo elemento, No esq, No dir, int nivel){
		this.elemento = elemento;
		this.esq = esq;
		this.dir = dir;
		this.nivel = nivel;
	}

	//atualiza o nivel do no
	public void setNivel(){
		this.nivel = 1 + Math.max(getNivel(esq), getNivel(dir));
	}

	//retorna o nivel do no
	public static int getNivel(No no){
		return (no == null) ? 0 : no.nivel;
	}
}

class AVL {
	private No raiz;

	public AVL(){
		raiz = null;
	}

	//compara dois modelos
	private static int compararModelo(String a, String b){
		return a.compareTo(b);
	}

	//insere o veiculo pela chave modelo
	public void inserir(Veiculo x){
		raiz = inserir(x, raiz);
	}

	private No inserir(Veiculo x, No i){
		if(i == null){
			i = new No(x);
		}else{
			int cmp = compararModelo(x.getModelo(), i.elemento.getModelo());

			if(cmp < 0){
				i.esq = inserir(x, i.esq);
			}else if(cmp > 0){
				i.dir = inserir(x, i.dir);
			}
		}

		return balancear(i);
	}

	//pesquisa o modelo mostrando o caminho percorrido
	public boolean pesquisar(String x){
		System.out.print("raiz");
		return pesquisar(x, raiz);
	}

	private boolean pesquisar(String x, No i){
		boolean resp;

		if(i == null){
			resp = false;
		}else{
			int cmp = compararModelo(x, i.elemento.getModelo());

			if(cmp == 0){
				resp = true;
			}else if(cmp < 0){
				System.out.print(" esq");
				resp = pesquisar(x, i.esq);
			}else{
				System.out.print(" dir");
				resp = pesquisar(x, i.dir);
			}
		}

		return resp;
	}

	//mostra em ordem
	public void caminharCentral(){
		caminharCentral(raiz);
	}

	private void caminharCentral(No i){
		if(i != null){
			caminharCentral(i.esq);
			System.out.println(i.elemento.format());
			caminharCentral(i.dir);
		}
	}

	//balanceia o no com rotacoes
	private No balancear(No no){
		if(no != null){
			int fator = No.getNivel(no.dir) - No.getNivel(no.esq);

			if(fator == 2){
				int fatorFilhoDir = No.getNivel(no.dir.dir) - No.getNivel(no.dir.esq);

				if(fatorFilhoDir == -1){
					no.dir = rotacionarDir(no.dir);
				}
				no = rotacionarEsq(no);
			}else if(fator == -2){
				int fatorFilhoEsq = No.getNivel(no.esq.dir) - No.getNivel(no.esq.esq);

				if(fatorFilhoEsq == 1){
					no.esq = rotacionarEsq(no.esq);
				}
				no = rotacionarDir(no);
			}else{
				no.setNivel();
			}
		}

		return no;
	}

	//rotacoes simples
	private No rotacionarDir(No no){
		No noEsq = no.esq;
		No noEsqDir = noEsq.dir;

		noEsq.dir = no;
		no.esq = noEsqDir;
		no.setNivel();
		noEsq.setNivel();

		return noEsq;
	}

	private No rotacionarEsq(No no){
		No noDir = no.dir;
		No noDirEsq = noDir.esq;

		noDir.esq = no;
		no.dir = noDirEsq;
		no.setNivel();
		noDir.setNivel();

		return noDir;
	}
}
public class Veiculos7{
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

		AVL arvore = new AVL();

		int id = sc.nextInt();
		while(id != -1){
			//inserindo na arvore
			arvore.inserir(buscar(veiculos, id));
			id = sc.nextInt();
		}

		sc.nextLine();

		boolean fim = false;
		while(!fim){
			String chave = sc.nextLine();

			if(chave.equals("FIM")){
				fim = true;
			}else{
				//pesquisando na arvore
				if(arvore.pesquisar(chave)){
					System.out.println(" SIM");
				}else{
					System.out.println(" NAO");
				}
			}
		}

		//mostrar
		arvore.caminharCentral();

		sc.close();
	}
}
