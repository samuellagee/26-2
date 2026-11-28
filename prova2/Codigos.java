import java.util.Scanner;

class No{
	No esq, dir;
	int cod;
	String nome;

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

	void verificar(int cod){
		if(pesquisa(cod, raiz) != -1){
			System.out.println(pesquisa(cod, raiz));
			if(pesquisa(cod, raiz) == 0) System.out.println("NENHUM");
			else System.out.println(ancestrais(cod, raiz));
		}
	}

	String ancestrais(int cod, No i){
		if(cod == i.cod) return "";

		String resp = "";
		if(cod < i.cod) resp = ancestrais(cod, i.esq);
		else if(cod > i.cod) resp = ancestrais(cod, i.dir);

		if(resp.length() == 0) return i.nome;
		return resp + " | " + i.nome; 	
	}

	int pesquisa(int cod, No i){
		int resp = -1;
		if(i != null){
			if(cod == i.cod) resp = resp + 1;
			else if(cod < i.cod) resp = 1 + pesquisa(cod, i.esq);
			else if(cod > i.cod) resp = 1 + pesquisa(cod, i.dir);
		}

		return resp;
	}
}

public class Codigos{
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
			
			int buscar = sc.nextInt();
			a.verificar(buscar);
		}
	}
}
