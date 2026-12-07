#include<iostream>
using namespace std;

int fibo_rec(int n){
	cout << "Chamando fibo_rec(" << n << ")" << endl;
	if(n<=1)
		return n;
	else
		return(fibo_rec(n-1)+fibo_rec(n-2));
}

int main(){
	int qtd;
	cout<<"Informe a quantidade de termos ";
	cin>>qtd;
	for(int i=0;i<qtd;i++)
		cout<<fibo_rec(i)<<" ";
}