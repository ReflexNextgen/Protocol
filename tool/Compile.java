import java.io.*; import java.net.*; import java.nio.file.*; import java.util.*; import org.teavm.tooling.*; import org.teavm.vm.*; import org.teavm.diagnostics.*; import org.teavm.backend.javascript.JSModuleType;
public class Compile {
    public static void main(String[] a) throws Exception {
        List<URL> urls=new ArrayList<>(); for(String p:a[0].split(":")) { File f=new File(p); if(f.isDirectory()&&p.endsWith("jars/teavm")) for(File j:f.listFiles()) urls.add(j.toURI().toURL()); else urls.add(f.toURI().toURL()); }
        TeaVMTool t=new TeaVMTool(); t.setTargetType(TeaVMTargetType.JAVASCRIPT); t.setMainClass("reflex.via.Main"); t.setClassLoader(new URLClassLoader(urls.toArray(new URL[0]),new ClassLoader(Compile.class.getClassLoader()){ boolean hide(String n){return n.startsWith("java")||n.startsWith("jdk")||n.startsWith("sun");} protected Class<?> loadClass(String n,boolean r) throws ClassNotFoundException { return super.loadClass(n,r);} public URL getResource(String n){return hide(n)?null:super.getResource(n);} public InputStream getResourceAsStream(String n){return hide(n)?null:super.getResourceAsStream(n);} public Enumeration<URL> getResources(String n) throws IOException {return hide(n)?Collections.emptyEnumeration():super.getResources(n);} }));
        t.setTargetDirectory(new File("build")); t.setTargetFileName("via.js"); boolean rel=a.length>1; t.setObfuscated(rel); t.setOptimizationLevel(rel?TeaVMOptimizationLevel.ADVANCED:TeaVMOptimizationLevel.SIMPLE); t.setJsModuleType(JSModuleType.UMD); t.setStrict(false); t.setAssertionsRemoved(true); t.setAsyncEnabled(false); t.setLog(new EmptyTeaVMToolLog());
        t.generate(); Map<String,Integer> m=new TreeMap<>(); Map<String,String> ex=new HashMap<>();
        for(Problem p:t.getProblemProvider().getSevereProblems()){ DefaultProblemTextConsumer c=new DefaultProblemTextConsumer(); p.render(c); String s=c.getText(); m.merge(s,1,Integer::sum); if(p.getLocation()!=null) ex.putIfAbsent(s,p.getLocation().getMethod()+""); }
        try(PrintWriter w=new PrintWriter("build/problems.txt")){ for(var e:m.entrySet()) w.println(e.getValue()+"\t"+e.getKey()+"\t<- "+ex.get(e.getKey())); }
        System.out.println(m.size()+" problems"); File f=new File("build/via.js"); System.out.println(f.exists()?f.length()+" bytes":"no output");
    }
}
