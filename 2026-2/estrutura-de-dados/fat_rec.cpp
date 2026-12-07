#include<iostream>
using namespace std;
int fatorial(int n){
	if(n==0)
		return 1;
	return n*fatorial(n-1);
}
int main(){
	int num;
	cout<<"Informe o numero ";
	cin>>num;
	cout<<"Fatorial de "<<num<<" = "<<fatorial(num);
	
}