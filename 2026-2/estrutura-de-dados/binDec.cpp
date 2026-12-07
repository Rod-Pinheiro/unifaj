#include<iostream>
#include<stack>
#include<cmath>
using namespace std;

int Bin_Dec(string bin){
	stack<char>pilha;
	for(size_t i=0;i<bin.size();i++)
	{
		if(bin[i]=='0'||bin[i]=='1'){
			pilha.push(bin[i] - '0');//transformar de char para int
		}else{
			cout<<"Numero invalido ";
			return 1;
		}
	}	
	int dec = 0;
	int pot = 0;
	while(!pilha.empty()){
		int bit = pilha.top();
		pilha.pop();
		dec+=bit*pow(2,pot);
		pot++;
	}
	return dec;	
}
int main(){
	string bin;
	cout<<"Digite o numero binario: ";
	cin>>bin;
	cout<<"Decimal = "<<Bin_Dec(bin)<<endl;
}

