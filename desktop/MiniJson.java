import java.io.*;
import java.util.*;
final class MiniJson {
    static final class Json {
        final String s; int i; Json(String s){this.s=s;}
        void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        char ch()throws IOException{if(i>=s.length())throw new IOException("Incomplete JSON.");return s.charAt(i);}
        Object parse()throws IOException{Object x=value(0);ws();if(i!=s.length())throw new IOException("Trailing JSON.");return x;}
        Object value(int depth)throws IOException{if(depth>70)throw new IOException("JSON depth.");ws();char c=ch();
            if(c=='"')return string();
            if(c=='{'){i++;Map<String,Object>m=new LinkedHashMap<>();ws();if(ch()=='}'){i++;return m;}for(;;){ws();String k=string();ws();expect(':');m.put(k,value(depth+1));ws();char a=ch();i++;if(a=='}')return m;if(a!=',')throw new IOException("JSON object.");}}
            if(c=='['){i++;List<Object>l=new ArrayList<>();ws();if(ch()==']'){i++;return l;}for(;;){l.add(value(depth+1));ws();char a=ch();i++;if(a==']')return l;if(a!=',')throw new IOException("JSON array.");}}
            if(s.startsWith("true",i)){i+=4;return true;}if(s.startsWith("false",i)){i+=5;return false;}if(s.startsWith("null",i)){i+=4;return null;}
            int start=i;while(i<s.length()&&"-+0123456789.eE".indexOf(s.charAt(i))>=0)i++;if(start==i)throw new IOException("Bad JSON token.");
            try{String n=s.substring(start,i);if(n.contains(".")||n.contains("e")||n.contains("E"))return Double.valueOf(n);return Long.valueOf(n);}catch(NumberFormatException e){throw new IOException("Bad JSON number.");}
        }
        void expect(char c)throws IOException{if(ch()!=c)throw new IOException("Bad JSON separator.");i++;}
        String string()throws IOException{expect('"');StringBuilder b=new StringBuilder();for(;;){char c=ch();i++;if(c=='"')return b.toString();if(c=='\\'){char e=ch();i++;switch(e){case '"','\\','/'->b.append(e);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{if(i+4>s.length())throw new IOException("Bad unicode.");try{b.append((char)Integer.parseInt(s.substring(i,i+4),16));}catch(NumberFormatException ex){throw new IOException("Bad unicode.");}i+=4;}default->throw new IOException("Bad escape.");}}else{if(c<32)throw new IOException("Bad control.");b.append(c);}}}
    }
}
