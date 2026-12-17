package com.gestionventas.vista;

import com.gestionventas.dao.ClienteDAO;
import com.gestionventas.dao.ProductoDAO;
import com.gestionventas.dao.VentaDAO;
import com.gestionventas.modelo.*;
import com.gestionventas.servicio.VentaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Dashboard Swing para administrar clientes, productos, ventas e historial. */
public class Dashboard extends JFrame {
    private static final Color NAVY = new Color(25, 37, 65), BLUE = new Color(54, 105, 220), BG = new Color(245, 247, 251);
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final VentaService ventaService = new VentaService();
    private final JPanel content = new JPanel(new BorderLayout(14, 14));
    private JLabel clientesKpi, productosKpi, stockKpi, ventasKpi, ingresosKpi;
    private JTable clientesTable, productosTable, ventasTable;
    private DefaultTableModel clientesModel, productosModel, ventasModel;

    public Dashboard() {
        setTitle("Sistema de Gestión de Ventas"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680)); setSize(1180, 760); setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout()); getContentPane().setBackground(BG);
        getContentPane().add(crearSidebar(), BorderLayout.WEST);
        content.setBackground(BG); content.setBorder(new EmptyBorder(24, 28, 24, 28));
        getContentPane().add(content, BorderLayout.CENTER); mostrarInicio();
    }

    private JPanel crearSidebar() {
        JPanel side = new JPanel(); side.setBackground(NAVY); side.setPreferredSize(new Dimension(225, 0));
        side.setBorder(new EmptyBorder(28, 16, 20, 16)); side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("  GESTIÓN"); brand.setForeground(Color.WHITE); brand.setFont(new Font("SansSerif", Font.BOLD, 19));
        side.add(brand); side.add(Box.createVerticalStrut(8));
        JLabel sub = new JLabel("  SISTEMA DE VENTAS"); sub.setForeground(new Color(170,185,215)); sub.setFont(new Font("SansSerif",Font.PLAIN,10));
        side.add(sub); side.add(Box.createVerticalStrut(42));
        agregarNav(side,"▦   Panel principal",this::mostrarInicio); agregarNav(side,"♙   Clientes",this::mostrarClientes);
        agregarNav(side,"▣   Productos",this::mostrarProductos); agregarNav(side,"＋   Nueva venta",this::nuevaVenta);
        agregarNav(side,"▤   Historial de ventas",this::mostrarHistorial);
        side.add(Box.createVerticalGlue()); JLabel footer=new JLabel("Java 21  •  MySQL");
        footer.setForeground(new Color(170,185,215)); footer.setFont(new Font("SansSerif",Font.PLAIN,11)); side.add(footer); return side;
    }
    private void agregarNav(JPanel side,String texto,Runnable accion){
        JButton b=new JButton(texto); b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(195,46));
        b.setForeground(new Color(235,240,250)); b.setBackground(NAVY); b.setFont(new Font("SansSerif",Font.PLAIN,14));
        b.setHorizontalAlignment(SwingConstants.LEFT); b.setBorder(new EmptyBorder(12,12,12,8)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e->accion.run()); side.add(b); side.add(Box.createVerticalStrut(7));
    }
    private void base(String titulo,String descripcion){
        content.removeAll(); JPanel head=new JPanel(); head.setOpaque(false); head.setLayout(new BoxLayout(head,BoxLayout.Y_AXIS));
        JLabel t=new JLabel(titulo); t.setFont(new Font("SansSerif",Font.BOLD,27)); t.setForeground(NAVY);
        JLabel d=new JLabel(descripcion); d.setFont(new Font("SansSerif",Font.PLAIN,13)); d.setForeground(new Color(115,125,145));
        head.add(t); head.add(Box.createVerticalStrut(6)); head.add(d); content.add(head,BorderLayout.NORTH);
    }
    private void mostrarInicio(){
        base("Panel principal","Resumen general de tu negocio"); JPanel body=new JPanel(new BorderLayout(14,18)); body.setOpaque(false);
        JPanel cards=new JPanel(new GridLayout(2,2,14,14)); cards.setOpaque(false);
        clientesKpi=new JLabel("—"); productosKpi=new JLabel("—"); stockKpi=new JLabel("—"); ventasKpi=new JLabel("—"); ingresosKpi=new JLabel("—");
        cards.add(kpi("CLIENTES REGISTRADOS",clientesKpi,"Personas en el sistema")); cards.add(kpi("PRODUCTOS",productosKpi,"Catálogo disponible"));
        cards.add(kpi("UNIDADES EN STOCK",stockKpi,"Inventario acumulado")); cards.add(kpi("VENTAS / INGRESOS",ventasKpi,"Cantidad de ventas registradas"));
        JPanel info=panelBlanco(); info.setLayout(new BorderLayout(8,8)); JLabel title=new JLabel("  Accesos rápidos"); title.setFont(new Font("SansSerif",Font.BOLD,17));
        JPanel actions=new JPanel(new GridLayout(1,3,12,12)); actions.setOpaque(false);
        actions.add(actionCard("Administrar clientes","Registrar, editar y eliminar",this::mostrarClientes));
        actions.add(actionCard("Administrar productos","Mantener el catálogo",this::mostrarProductos));
        actions.add(actionCard("Historial de ventas","Consultar operaciones y detalles",this::mostrarHistorial));
        info.add(title,BorderLayout.NORTH); info.add(actions,BorderLayout.CENTER); body.add(cards,BorderLayout.NORTH); body.add(info,BorderLayout.CENTER);
        content.add(body,BorderLayout.CENTER); actualizarKpis(); content.revalidate(); content.repaint();
    }
    private JPanel kpi(String titulo,JLabel valor,String pie){
        JPanel p=panelBlanco(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); JLabel l=new JLabel(titulo);
        l.setFont(new Font("SansSerif",Font.BOLD,10)); l.setForeground(new Color(110,120,140)); valor.setFont(new Font("SansSerif",Font.BOLD,30)); valor.setForeground(NAVY);
        JLabel f=new JLabel(pie); f.setForeground(new Color(125,135,150)); f.setFont(new Font("SansSerif",Font.PLAIN,11));
        p.add(l);p.add(Box.createVerticalStrut(10));p.add(valor);p.add(Box.createVerticalStrut(5));p.add(f);return p;
    }
    private JPanel actionCard(String titulo,String detalle,Runnable run){
        JPanel p=panelBlanco();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); JLabel t=new JLabel(titulo);t.setFont(new Font("SansSerif",Font.BOLD,14));t.setForeground(NAVY);
        JLabel d=new JLabel("<html>"+detalle+"</html>");d.setFont(new Font("SansSerif",Font.PLAIN,12));d.setForeground(Color.GRAY);
        JButton b=new JButton("Abrir →");estiloBoton(b);b.addActionListener(e->run.run());p.add(t);p.add(Box.createVerticalStrut(10));p.add(d);p.add(Box.createVerticalGlue());p.add(b);return p;
    }

    private void mostrarClientes(){
        base("Clientes","Administra la información de tus clientes"); clientesModel=modelo("ID","Nombre","Documento","Correo","Teléfono");
        clientesTable=new JTable(clientesModel); estiloTabla(clientesTable); TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(clientesModel); clientesTable.setRowSorter(sorter);
        JTextField filtro=new JTextField(18); filtro.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){filtrar();} public void removeUpdate(javax.swing.event.DocumentEvent e){filtrar();} public void changedUpdate(javax.swing.event.DocumentEvent e){filtrar();}
            private void filtrar(){sorter.setRowFilter(filtro.getText().trim().isEmpty()?null:RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(filtro.getText().trim())));}
        });
        JPanel body=panelBlanco();body.setLayout(new BorderLayout(10,12));body.add(new JScrollPane(clientesTable),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.setOpaque(false);JButton add=new JButton("＋ Registrar"),edit=new JButton("Editar"),del=new JButton("Eliminar"),refresh=new JButton("Actualizar");
        for(JButton b:new JButton[]{add,edit,del,refresh})estiloBoton(b); add.addActionListener(e->dialogoCliente(null));edit.addActionListener(e->editarCliente());
        del.addActionListener(e->eliminarCliente());refresh.addActionListener(e->cargarClientes());buttons.add(new JLabel("Buscar: "));buttons.add(filtro);buttons.add(refresh);buttons.add(edit);buttons.add(del);buttons.add(add);
        body.add(buttons,BorderLayout.SOUTH);content.add(body,BorderLayout.CENTER);cargarClientes();content.revalidate();content.repaint();
    }
    private void dialogoCliente(Cliente actual){
        JTextField nombre=new JTextField(actual==null?"":actual.getNombre()),doc=new JTextField(actual==null?"":actual.getDocumento());
        JTextField correo=new JTextField(actual==null?"":actual.getCorreo()),tel=new JTextField(actual==null?"":actual.getTelefono());
        JPanel p=formulario(new String[]{"Nombre","Documento (5-20 caracteres)","Correo","Teléfono"},new JTextField[]{nombre,doc,correo,tel});
        if(JOptionPane.showConfirmDialog(this,p,actual==null?"Registrar cliente":"Editar cliente",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{Cliente c=new Cliente(actual==null?0:actual.getId(),nombre.getText(),doc.getText(),correo.getText(),tel.getText());if(actual==null)clienteDAO.registrar(c);else clienteDAO.actualizar(c);
                cargarClientes();actualizarKpis();mensaje("Cliente guardado correctamente.");}catch(Exception ex){error(ex);}}
    }
    private Cliente clienteSeleccionado(){int row=clientesTable.getSelectedRow();if(row<0){mensaje("Selecciona un cliente de la tabla.");return null;}int id=(int)clientesTable.getValueAt(row,0);try{return clienteDAO.buscarPorId(id);}catch(Exception ex){error(ex);return null;}}
    private void editarCliente(){Cliente c=clienteSeleccionado();if(c!=null)dialogoCliente(c);}
    private void eliminarCliente(){Cliente c=clienteSeleccionado();if(c==null)return;if(JOptionPane.showConfirmDialog(this,"¿Eliminar a "+c.getNombre()+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{clienteDAO.eliminar(c.getId());cargarClientes();actualizarKpis();mensaje("Cliente eliminado.");}catch(Exception ex){error(new SQLException("No se puede eliminar: el cliente puede tener ventas asociadas.",ex));}}}
    private void cargarClientes(){try{clientesModel.setRowCount(0);for(Cliente c:clienteDAO.listar())clientesModel.addRow(new Object[]{c.getId(),c.getNombre(),c.getDocumento(),c.getCorreo(),c.getTelefono()});}catch(Exception ex){error(ex);}}

    private void mostrarProductos(){
        base("Productos","Consulta y registra productos físicos o digitales");productosModel=modelo("ID","Nombre","Tipo","Precio (S/)","Stock","Descripción");productosTable=new JTable(productosModel);estiloTabla(productosTable);
        TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(productosModel);productosTable.setRowSorter(sorter);JTextField filtro=new JTextField(18);
        filtro.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){f();}public void removeUpdate(javax.swing.event.DocumentEvent e){f();}public void changedUpdate(javax.swing.event.DocumentEvent e){f();}private void f(){sorter.setRowFilter(filtro.getText().trim().isEmpty()?null:RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(filtro.getText().trim())));}});
        JPanel body=panelBlanco();body.setLayout(new BorderLayout(10,12));body.add(new JScrollPane(productosTable),BorderLayout.CENTER);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.setOpaque(false);
        JButton add=new JButton("＋ Registrar"),edit=new JButton("Editar"),del=new JButton("Eliminar"),refresh=new JButton("Actualizar");for(JButton b:new JButton[]{add,edit,del,refresh})estiloBoton(b);
        add.addActionListener(e->dialogoProducto(null));edit.addActionListener(e->editarProducto());del.addActionListener(e->eliminarProducto());refresh.addActionListener(e->cargarProductos());
        buttons.add(new JLabel("Buscar: "));buttons.add(filtro);buttons.add(refresh);buttons.add(edit);buttons.add(del);buttons.add(add);body.add(buttons,BorderLayout.SOUTH);
        content.add(body,BorderLayout.CENTER);cargarProductos();content.revalidate();content.repaint();
    }
    private void dialogoProducto(Producto actual){
        JTextField nombre=new JTextField(actual==null?"":actual.getNombre()),precio=new JTextField(actual==null?"":String.valueOf(actual.getPrecio()));
        JTextField stock=new JTextField(actual==null?"":String.valueOf(actual.getStock())),desc=new JTextField(actual==null?"":actual.getDescripcion());
        JComboBox<String> tipo=new JComboBox<>(new String[]{"FISICO","DIGITAL"});if(actual!=null)tipo.setSelectedItem(actual.getTipo());
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Nombre"));p.add(nombre);p.add(new JLabel("Tipo"));p.add(tipo);p.add(new JLabel("Precio"));p.add(precio);p.add(new JLabel("Stock"));p.add(stock);p.add(new JLabel("Descripción"));p.add(desc);
        if(JOptionPane.showConfirmDialog(this,p,actual==null?"Registrar producto":"Editar producto",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){try{
            double pr=Double.parseDouble(precio.getText().replace(',','.'));int st=Integer.parseInt(stock.getText());String ty=(String)tipo.getSelectedItem();int id=actual==null?0:actual.getId();
            Producto prod="FISICO".equals(ty)?new ProductoFisico(id,nombre.getText(),pr,st,desc.getText()):new ProductoDigital(id,nombre.getText(),pr,st,desc.getText());
            if(actual==null)productoDAO.registrar(prod);else productoDAO.actualizar(prod);cargarProductos();actualizarKpis();mensaje("Producto guardado correctamente.");}catch(Exception ex){error(ex);}}
    }
    private Producto productoSeleccionado(){int row=productosTable.getSelectedRow();if(row<0){mensaje("Selecciona un producto de la tabla.");return null;}try{return productoDAO.buscarPorId((int)productosTable.getValueAt(row,0));}catch(Exception ex){error(ex);return null;}}
    private void editarProducto(){Producto p=productoSeleccionado();if(p!=null)dialogoProducto(p);}
    private void eliminarProducto(){Producto p=productoSeleccionado();if(p==null)return;if(JOptionPane.showConfirmDialog(this,"¿Eliminar el producto "+p.getNombre()+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try{productoDAO.eliminar(p.getId());cargarProductos();actualizarKpis();mensaje("Producto eliminado.");}catch(Exception ex){error(new SQLException("No se puede eliminar: el producto puede estar incluido en ventas.",ex));}}}
    private void cargarProductos(){try{productosModel.setRowCount(0);for(Producto p:productoDAO.listar())productosModel.addRow(new Object[]{p.getId(),p.getNombre(),p.getTipo(),String.format("%.2f",p.getPrecio()),p.getStock(),p.getDescripcion()});}catch(Exception ex){error(ex);}}

    private void nuevaVenta(){
        try{List<Cliente> clientes=clienteDAO.listar();List<Producto> productos=productoDAO.listar();if(clientes.isEmpty()||productos.isEmpty()){mensaje("Registra al menos un cliente y un producto antes de vender.");return;}
            JComboBox<Cliente> clienteBox=new JComboBox<>(clientes.toArray(new Cliente[0]));DefaultTableModel detalle=modelo("ID producto","Producto","Precio","Cantidad");JTable tabla=new JTable(detalle);estiloTabla(tabla);
            JComboBox<Producto> productoBox=new JComboBox<>(productos.toArray(new Producto[0]));JSpinner cantidad=new JSpinner(new SpinnerNumberModel(1,1,9999,1));
            JPanel top=new JPanel(new GridLayout(2,2,8,8));top.add(new JLabel("Cliente"));top.add(clienteBox);top.add(new JLabel("Producto"));top.add(productoBox);
            JButton agregar=new JButton("Agregar producto");agregar.addActionListener(e->{Producto pr=(Producto)productoBox.getSelectedItem();int q=(Integer)cantidad.getValue();if(pr!=null){try{
                int acumulada=q;for(int i=0;i<detalle.getRowCount();i++)if((int)detalle.getValueAt(i,0)==pr.getId())acumulada+=(int)detalle.getValueAt(i,3);
                if("FISICO".equals(pr.getTipo())&&acumulada>pr.getStock())throw new IllegalArgumentException("La cantidad acumulada supera el stock disponible.");
                detalle.addRow(new Object[]{pr.getId(),pr.getNombre(),String.format("S/ %.2f",pr.getPrecio()),q});}catch(Exception ex){error(ex);}}});
            JPanel center=new JPanel(new BorderLayout(6,6));center.add(top,BorderLayout.NORTH);center.add(new JScrollPane(tabla),BorderLayout.CENTER);JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.add(new JLabel("Cantidad:"));bottom.add(cantidad);bottom.add(agregar);center.add(bottom,BorderLayout.SOUTH);
            if(JOptionPane.showConfirmDialog(this,center,"Nueva venta",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){if(detalle.getRowCount()==0){mensaje("Agrega al menos un producto.");return;}
                Venta venta=new Venta(0,(Cliente)clienteBox.getSelectedItem());for(int i=0;i<detalle.getRowCount();i++){int id=(int)detalle.getValueAt(i,0),q=(int)detalle.getValueAt(i,3);Producto pr=productoDAO.buscarPorId(id);venta.agregarDetalle(new DetalleVenta(pr,q));}
                int id=ventaService.confirmarVenta(venta);mensaje(String.format("Venta #%d registrada.\nSubtotal: S/ %.2f\nDescuento: S/ %.2f\nTOTAL: S/ %.2f",id,venta.calcularSubtotal(),venta.calcularDescuento(),venta.calcularTotal()));actualizarKpis();}
        }catch(Exception ex){error(ex);}
    }

    private void mostrarHistorial(){
        base("Historial de ventas","Consulta las ventas registradas y revisa el detalle de cada operación");ventasModel=modelo("ID","Fecha","Cliente","Subtotal (S/)","Descuento (S/)","Total (S/)");ventasTable=new JTable(ventasModel);estiloTabla(ventasTable);
        JPanel body=panelBlanco();body.setLayout(new BorderLayout(10,12));body.add(new JScrollPane(ventasTable),BorderLayout.CENTER);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.setOpaque(false);
        JButton detail=new JButton("Ver detalle"),refresh=new JButton("Actualizar");estiloBoton(detail);estiloBoton(refresh);detail.addActionListener(e->verDetalleVenta());refresh.addActionListener(e->cargarVentas());buttons.add(refresh);buttons.add(detail);body.add(buttons,BorderLayout.SOUTH);
        content.add(body,BorderLayout.CENTER);cargarVentas();content.revalidate();content.repaint();
    }
    private void cargarVentas(){try{ventasModel.setRowCount(0);for(Object[] v:ventaDAO.listarVentas())ventasModel.addRow(new Object[]{v[0],v[1],v[2],String.format("%.2f",v[3]),String.format("%.2f",v[4]),String.format("%.2f",v[5])});}catch(Exception ex){error(ex);}}
    private void verDetalleVenta(){int row=ventasTable.getSelectedRow();if(row<0){mensaje("Selecciona una venta.");return;}try{
        int id=(int)ventasTable.getValueAt(row,0);DefaultTableModel m=modelo("ID producto","Producto","Cantidad","Precio unitario","Importe");
        for(Object[] d:ventaDAO.listarDetalles(id))m.addRow(new Object[]{d[0],d[1],d[2],String.format("S/ %.2f",d[3]),String.format("S/ %.2f",d[4])});
        JTable t=new JTable(m);estiloTabla(t);JOptionPane.showMessageDialog(this,new JScrollPane(t),"Detalle de venta #"+id,JOptionPane.INFORMATION_MESSAGE);
    }catch(Exception ex){error(ex);}}

    private void actualizarKpis(){try{
        List<Cliente> cs=clienteDAO.listar();List<Producto> ps=productoDAO.listar();List<Object[]> vs=ventaDAO.listarVentas();
        if(clientesKpi!=null)clientesKpi.setText(String.valueOf(cs.size()));if(productosKpi!=null)productosKpi.setText(String.valueOf(ps.size()));
        if(stockKpi!=null)stockKpi.setText(String.valueOf(ps.stream().mapToInt(Producto::getStock).sum()));
        if(ventasKpi!=null){double ingresos=vs.stream().mapToDouble(v->(double)v[5]).sum();ventasKpi.setText(vs.size()+" / S/ "+String.format("%.2f",ingresos));}
    }catch(Exception ex){error(ex);}}
    private JPanel formulario(String[] labels,JTextField[] fields){JPanel p=new JPanel(new GridLayout(labels.length,2,8,8));for(int i=0;i<labels.length;i++){p.add(new JLabel(labels[i]));p.add(fields[i]);}return p;}
    private DefaultTableModel modelo(String... cols){return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    private JPanel panelBlanco(){JPanel p=new JPanel();p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230,234,241)),new EmptyBorder(18,18,18,18)));return p;}
    private void estiloTabla(JTable t){t.setRowHeight(30);t.setFont(new Font("SansSerif",Font.PLAIN,12));t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12));t.getTableHeader().setBackground(new Color(239,243,249));t.setSelectionBackground(new Color(222,233,255));}
    private void estiloBoton(JButton b){b.setBackground(BLUE);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setBorder(new EmptyBorder(9,15,9,15));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));}
    private void mensaje(String s){JOptionPane.showMessageDialog(this,s,"Sistema de ventas",JOptionPane.INFORMATION_MESSAGE);}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"No se pudo completar",JOptionPane.ERROR_MESSAGE);}
}
