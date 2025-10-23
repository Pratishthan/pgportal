	function fetchInv_url(){
		 var arr=window.location.pathname.split('/');
		   var path=arr[1];
		   var invoice_war = 'invoice';
		   if(path.charAt(0)=='t'){
			   invoice_war = 'tinvoice';
		   }else{
			   invoice_war = 'invoice';
		   }
		   return '/'+invoice_war;
	}