import java.util.Scanner;

class No{
	int cod;
	String nome;
	No esq, dir;

	public No(int cod, String nome){
		this.cod = cod;
		this.nome = nome;
		esq = dir = null;
	}
}

class Arvore{
	No raiz;

	public Arvore(){
		raiz = null;
	}

	void inserir(int cod, String nome){
		raiz = inserir(cod, nome, raiz);
	}

	No inserir(int cod, String nome, No i){
		if(i == null){
			i = new No(cod, nome);
		}
		else if(cod < i.cod){
			i.esq = inserir(cod, nome, i.esq);
		}
		else if(cod > i.cod){
			i.dir = inserir(cod, nome, i.dir);
		}

		return i;
	}

	void altura(int cod){
		int a = pesquisar(cod, raiz);
		System.out.println(a);
	}

	int pesquisar(int cod, No i){
		if(i == null) return -1;
		else if(cod == i.cod) return calcularAltura(i);
		else if(cod < i.cod) return pesquisar(cod, i.esq);
		else return pesquisar(cod, i.dir);
	}	

	int calcularAltura(No i){
		if(i == null) return -1;
		
		int hEsq = calcularAltura(i.esq);
		int hDir = calcularAltura(i.dir);

		if(hEsq > hDir) return hEsq + 1;
		else return hDir + 1;
	}

	void caminharPre(No i){
		if(i != null){
			System.out.print(i.cod + " " + i.nome + " ");
			caminharPre(i.esq);
			caminharPre(i.dir);
		}
	}
}

class Pesquisadores{
	public static void main(String[] args){
		Scanner sc = new Scanner(System.in);

		while(sc.hasNext()){
			Arvore a = new Arvore();
			int n = sc.nextInt();
			for(int i = 0; i < n; i++){
				int cod = sc.nextInt();
				String nome = sc.nextLine().trim();
				a.inserir(cod, nome);
			}
			int codP = sc.nextInt();
			a.altura(codP);
			a.caminharPre(a.raiz);
			
		}
	}
}
