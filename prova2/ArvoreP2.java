import java.util.Scanner;

class No{
	int ano;
	String nome;
	No esq, dir;

	public No(int ano, String nome){
		this.ano = ano;
		this.nome = nome;
		esq = dir = null;
	}
}

class Arvore{
	No raiz;
	
	public Arvore(){
		raiz = null;
	}

	void inserir(int ano, String nome){
		raiz = inserir(ano, nome, raiz);
	}

	No inserir(int ano, String nome, No i){
		if(i == null){
			i = new No(ano, nome);
		}
		else if(nome.compareTo(i.nome) < 0){
			i.esq = inserir(ano, nome, i.esq);
		}
		else if(nome.compareTo(i.nome) > 0){
			i.dir = inserir(ano, nome, i.dir);
		}
		
		return i;
	}

	int altura(){
		return altura(raiz); 
	}

	int altura(No i){
		int resp = 0;
		if(i == null){
			return -1;
		}
		
		int hEsq = altura(i.esq);
		int hDir = altura(i.dir);

		if(hEsq > hDir){
			resp = hEsq + 1;
		}
		else{
			resp = hDir + 1;
		}

		return resp;
	}

	void caminharPos(No i){
		if(i != null){
			caminharPos(i.esq);
			caminharPos(i.dir);
			System.out.print(i.nome + " " + i.ano + " ");
		}
	}
}

class ArvoreP2{
	public static void main(String[] args){
		Scanner sc = new Scanner(System.in);

		Arvore a1 = new Arvore();
		while(sc.hasNext()){
			int ano = sc.nextInt();
			String nome = sc.nextLine().trim();

			a1.inserir(ano, nome);
		}
		
		System.out.println(a1.altura());
		a1.caminharPos(a1.raiz);
	}
}
