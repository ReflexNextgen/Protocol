import java.io.*; import java.nio.file.*; import java.util.*; import java.util.zip.*; import org.teavm.asm.*; import org.teavm.asm.commons.*; import static org.teavm.asm.Opcodes.*;
public class Transform {
    static Set<String> lib=new HashSet<>(), hand=new HashSet<>(), missM=new HashSet<>(); static Map<String,byte[]> in=new TreeMap<>();
    static class Stub { boolean itf, exc; Set<String> m=new TreeSet<>(), sm=new TreeSet<>(), f=new TreeSet<>(), sf=new TreeSet<>(); }
    static Map<String,Stub> stubs=new TreeMap<>(); static Set<String> extraHand=new HashSet<>(); static Map<String,String> extraGen=new TreeMap<>();
    static final String P="reflex/jdk/", EX="reflex/jdk/Extra";
    static boolean ext(String n){return n.startsWith("java/")||n.startsWith("javax/")||n.startsWith("com/velocitypowered/")||n.startsWith("sun/");}
    static boolean missing(String n){return ext(n)&&!lib.contains(n)&&!n.startsWith("javax/annotation/")&&!n.startsWith("java/lang/invoke/")&&!n.startsWith("java/lang/runtime/");}
    static String map(String n){ if(n.equals("java/util/UUID"))return P+"UUID"; return missing(n)?P+(hand.contains(P+last(n))?last(n):"x/"+n.replace('/','_')):n; }
    static String last(String n){return n.substring(n.lastIndexOf('/')+1);}
    static Stub stub(String n){Stub s=stubs.computeIfAbsent(n,k->new Stub()); if(n.endsWith("Exception"))s.exc=true; return s;}
    public static void main(String[] a) throws Exception {
        for(String l:Files.readAllLines(Path.of("build/classlib.txt"))){ var m=java.util.regex.Pattern.compile("org/teavm/classlib/(java.*)/T([^/]+)\\.class").matcher(l.trim()); if(m.matches()) lib.add(m.group(1)+"/"+m.group(2).replace("$T","$")); }
        Path sh=Path.of("build/shim"); try(var w=Files.walk(sh)){ for(Path p:(Iterable<Path>)w::iterator) if(p.toString().endsWith(".class")) hand.add(sh.relativize(p).toString().replace(".class","")); }
        new ClassReader(Files.readAllBytes(sh.resolve(EX+".class"))).accept(new ClassVisitor(ASM9){public MethodVisitor visitMethod(int x,String n,String d,String s,String[] e){extraHand.add(n+d);return null;}},0);
        if(Files.exists(Path.of("missing.txt"))) missM.addAll(Files.readAllLines(Path.of("missing.txt")));
        for(int i=1;i<a.length;i++) load(a[i]);
        Remapper r=new Remapper(){public String map(String n){return Transform.map(n);}};
        ZipOutputStream z=new ZipOutputStream(new FileOutputStream(a[0])); z.setLevel(1);
        for(var e:in.entrySet()){ if(!e.getKey().endsWith(".class")){ put(z,e.getKey(),e.getValue()); continue; }
            ClassReader cr=new ClassReader(e.getValue()); ClassWriter cw=new ClassWriter(0); ClassVisitor rm=new ClassRemapper(cw,r);
            cr.accept(new ClassVisitor(ASM9,rm){
                public void visit(int v,int ac,String n,String s,String su,String[] is){ if(su!=null&&missing(su))stub(su); for(String i:is)if(missing(i))stub(i).itf=true; super.visit(v,ac,n,s,su,is);}
                public MethodVisitor visitMethod(int ac,String n,String d,String s,String[] ex){ return new MethodVisitor(ASM9,super.visitMethod(ac,n,d,s,ex)){
                    public void visitTypeInsn(int o,String t){ if(o==NEW&&missM.contains(t+".<new>")){} super.visitTypeInsn(o,t);}
                    public void visitFieldInsn(int o,String ow,String n,String d){ if(missing(ow)) (o==GETSTATIC||o==PUTSTATIC?stub(ow).sf:stub(ow).f).add(n+" "+d); super.visitFieldInsn(o,ow,n,d);}
                    public void visitMethodInsn(int o,String ow,String n,String d,boolean itf){
                        if(missing(ow)){ Stub st=stub(ow); if(itf)st.itf=true; (o==INVOKESTATIC?st.sm:st.m).add(n+" "+d); }
                        else if(missM.contains(ow+"."+n+d)&&!n.equals("<init>")){ String nd=o==INVOKESTATIC?d:"(L"+ow+";"+d.substring(1); String nn=last(ow).replace('$','_')+"_"+n; String md=r.mapMethodDesc(nd); if(!extraHand.contains(nn+md)) extraGen.put(nn+md,nn+" "+md); super.visitMethodInsn(INVOKESTATIC,EX+(extraHand.contains(nn+md)?"":"Gen"),nn,nd,false); return; }
                        super.visitMethodInsn(o,ow,n,d,itf); }
                }; }
            },0); put(z,e.getKey(),cw.toByteArray()); }
        for(String n:new ArrayList<>(hand)) put(z,n+".class",Files.readAllBytes(sh.resolve(n+".class")));
        for(String t:allTypes()) stub(t);
        for(var e:stubs.entrySet()){ String n=map(e.getKey()); if(hand.contains(n))continue; Stub s=e.getValue(); ClassWriter cw=new ClassWriter(0); String su=s.exc?"java/lang/Exception":"java/lang/Object";
            cw.visit(V17,ACC_PUBLIC|(s.itf?ACC_INTERFACE|ACC_ABSTRACT:0)|ACC_SUPER,n,null,su,null); if(!s.itf&&!s.m.contains("<init> ()V")) s.m.add("<init> ()V");
            for(String m:s.m) meth(cw,s.itf?ACC_PUBLIC:ACC_PUBLIC,m,r,su,s.itf); for(String m:s.sm) meth(cw,ACC_PUBLIC|ACC_STATIC,m,r,su,false); for(String f:s.f)cw.visitField(ACC_PUBLIC,f.split(" ")[0],r.mapDesc(f.split(" ")[1]),null,null); for(String f:s.sf)cw.visitField(ACC_PUBLIC|ACC_STATIC,f.split(" ")[0],r.mapDesc(f.split(" ")[1]),null,null);
            cw.visitEnd(); put(z,n+".class",cw.toByteArray()); }
        ClassWriter cw=new ClassWriter(0); cw.visit(V17,ACC_PUBLIC|ACC_SUPER,EX+"Gen",null,"java/lang/Object",null); for(String m:extraGen.values()) meth(cw,ACC_PUBLIC|ACC_STATIC,m,r,null,false); cw.visitEnd(); put(z,EX+"Gen.class",cw.toByteArray()); z.close();
        System.out.println("stubbed "+stubs.keySet().stream().filter(x->!hand.contains(map(x))).toList().size()+" classes, "+extraGen.size()+" methods: "+extraGen.values());
    }
    static Set<String> seen=new TreeSet<>();
    static Set<String> allTypes(){ Remapper c=new Remapper(){public String map(String n){ if(missing(n))seen.add(n); return n;}}; for(var e:in.entrySet()) if(e.getKey().endsWith(".class")) new ClassReader(e.getValue()).accept(new ClassRemapper(new ClassWriter(0),c),0); return seen; }
    static void meth(ClassWriter cw,int ac,String m,Remapper r,String su,boolean itf){ String n=m.split(" ")[0], d=r.mapMethodDesc(m.split(" ")[1]); MethodVisitor v=cw.visitMethod(ac,n,d,null,null); v.visitCode(); int l=(Type.getArgumentsAndReturnSizes(d)>>2)+1; 
        if(n.equals("<init>")){ v.visitVarInsn(ALOAD,0); v.visitMethodInsn(INVOKESPECIAL,su,"<init>","()V",false); v.visitInsn(RETURN); v.visitMaxs(1,l);} else { v.visitTypeInsn(NEW,"java/lang/UnsupportedOperationException"); v.visitInsn(DUP); v.visitLdcInsn(n); v.visitMethodInsn(INVOKESPECIAL,"java/lang/UnsupportedOperationException","<init>","(Ljava/lang/String;)V",false); v.visitInsn(ATHROW); v.visitMaxs(3,l);} v.visitEnd(); }
    static void load(String p) throws IOException { File f=new File(p); if(f.isDirectory()){ Path b=f.toPath(); try(var w=Files.walk(b)){ for(Path q:(Iterable<Path>)w::iterator) if(Files.isRegularFile(q)) in.putIfAbsent(b.relativize(q).toString(),Files.readAllBytes(q)); } } else try(ZipFile z=new ZipFile(f)){ for(var e:Collections.list(z.entries())) if(!e.isDirectory()&&!e.getName().startsWith("META-INF")) in.putIfAbsent(e.getName(),z.getInputStream(e).readAllBytes()); } }
    static Set<String> done=new HashSet<>(); static void put(ZipOutputStream z,String n,byte[] b) throws IOException { if(!done.add(n))return; z.putNextEntry(new ZipEntry(n)); z.write(b); z.closeEntry(); }
}
