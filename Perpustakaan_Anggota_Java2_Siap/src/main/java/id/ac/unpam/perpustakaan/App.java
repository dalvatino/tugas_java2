package id.ac.unpam.perpustakaan;

import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class App {
    static final String URL = "jdbc:mysql://localhost:3306/db_perpustakaan_baru?useSSL=false&serverTimezone=Asia/Jakarta";
    static final String DB_USER = "root";
    static final String DB_PASS = ""; // sesuaikan dengan password MySQL di komputer
    static Connection conn;
    static String activeUser;

    static Connection db() throws SQLException {
        if (conn == null || conn.isClosed()) conn = DriverManager.getConnection(URL, DB_USER, DB_PASS);
        return conn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }

    static class LoginFrame extends JFrame {
        JTextField user = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        LoginFrame() {
            setTitle("Login - Perpustakaan"); setSize(380,230); setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            JPanel p = new JPanel(new GridLayout(3,2,10,12)); p.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
            p.add(new JLabel("Username")); p.add(user); p.add(new JLabel("Password")); p.add(pass);
            JButton masuk = new JButton("Login"); JButton keluar = new JButton("Keluar");
            p.add(masuk); p.add(keluar); add(p);
            masuk.addActionListener(e -> login());
            pass.addActionListener(e -> login());
            keluar.addActionListener(e -> System.exit(0));
        }
        void login() {
            String sql = "SELECT username FROM users WHERE username=? AND password=?";
            try (PreparedStatement ps = db().prepareStatement(sql)) {
                ps.setString(1,user.getText().trim()); ps.setString(2,new String(pass.getPassword()));
                try (ResultSet rs=ps.executeQuery()) {
                    if (rs.next()) { activeUser=rs.getString("username"); dispose(); new MainFrame().setVisible(true); }
                    else JOptionPane.showMessageDialog(this,"Username atau password salah.","Login gagal",JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) { error(this,ex); }
        }
    }

    static class MainFrame extends JFrame {
        JTextField id=new JTextField(10), nama=new JTextField(18), tempat=new JTextField(12),
          lahir=new JTextField("2000-01-01",10), alamat=new JTextField(18), hp=new JTextField(12),
          email=new JTextField(18), daftar=new JTextField(LocalDate.now().toString(),10), cari=new JTextField(18);
        JComboBox<String> jk=new JComboBox<>(new String[]{"Laki-laki","Perempuan"});
        JComboBox<String> status=new JComboBox<>(new String[]{"Aktif","Tidak Aktif"});
        DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Nama","Jenis Kelamin","Tempat Lahir","Tgl Lahir","Alamat","No. HP","Email","Tgl Daftar","Status"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable table=new JTable(model);
        MainFrame() {
            setTitle("Sistem Informasi Anggota Perpustakaan"); setSize(1180,680);
            setLocationRelativeTo(null); setDefaultCloseOperation(EXIT_ON_CLOSE);
            JLabel session=new JLabel("Login sebagai: "+activeUser);
            JButton logout=new JButton("Logout"), simpan=new JButton("Simpan"), ubah=new JButton("Ubah"),
              hapus=new JButton("Hapus"), reset=new JButton("Reset"), cetak=new JButton("Cetak Laporan"), cariBtn=new JButton("Cari");
            JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT)); top.add(session); top.add(logout); top.add(cetak);
            logout.addActionListener(e -> { if(JOptionPane.showConfirmDialog(this,"Yakin ingin logout?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){activeUser=null;dispose();new LoginFrame().setVisible(true);} });
            cetak.addActionListener(e -> report());
            JPanel form=new JPanel(new GridLayout(5,4,8,8)); form.setBorder(BorderFactory.createTitledBorder("Form Data Anggota"));
            addField(form,"ID Anggota",id); addField(form,"Nama Lengkap",nama); addField(form,"Jenis Kelamin",jk); addField(form,"Tempat Lahir",tempat);
            addField(form,"Tanggal Lahir (YYYY-MM-DD)",lahir); addField(form,"Alamat",alamat); addField(form,"No. HP",hp); addField(form,"Email",email);
            addField(form,"Tanggal Daftar (YYYY-MM-DD)",daftar); addField(form,"Status",status);
            JPanel actions=new JPanel(); for(JButton b:new JButton[]{simpan,ubah,hapus,reset}) actions.add(b);
            JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT)); search.add(new JLabel("Pencarian:"));search.add(cari);search.add(cariBtn);
            JPanel north=new JPanel(new BorderLayout()); north.add(top,BorderLayout.NORTH); north.add(form,BorderLayout.CENTER); north.add(actions,BorderLayout.SOUTH);
            add(north,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER); add(search,BorderLayout.SOUTH);
            simpan.addActionListener(e->save(false)); ubah.addActionListener(e->save(true));
            hapus.addActionListener(e->delete()); reset.addActionListener(e->clear());
            cariBtn.addActionListener(e->load(cari.getText().trim()));
            cari.addActionListener(e->load(cari.getText().trim()));
            table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)fill();});
            load("");
        }
        void addField(JPanel p,String label,Component c){p.add(new JLabel(label));p.add(c);}
        void load(String keyword) {
            model.setRowCount(0);
            String sql="SELECT * FROM anggota WHERE id_anggota LIKE ? OR nama_lengkap LIKE ? OR no_hp LIKE ? ORDER BY id_anggota";
            try(PreparedStatement ps=db().prepareStatement(sql)){
                String k="%"+keyword+"%"; for(int i=1;i<=3;i++)ps.setString(i,k);
                try(ResultSet rs=ps.executeQuery()){while(rs.next())model.addRow(new Object[]{rs.getString("id_anggota"),rs.getString("nama_lengkap"),rs.getString("jenis_kelamin"),rs.getString("tempat_lahir"),rs.getDate("tanggal_lahir"),rs.getString("alamat"),rs.getString("no_hp"),rs.getString("email"),rs.getDate("tanggal_daftar"),rs.getString("status")});}
            }catch(SQLException ex){error(this,ex);}
        }
        void fill(){int r=table.getSelectedRow(); if(r<0)return; id.setText(v(r,0));nama.setText(v(r,1));jk.setSelectedItem(v(r,2));tempat.setText(v(r,3));lahir.setText(v(r,4));alamat.setText(v(r,5));hp.setText(v(r,6));email.setText(v(r,7));daftar.setText(v(r,8));status.setSelectedItem(v(r,9));id.setEditable(false);}
        String v(int r,int c){Object o=model.getValueAt(r,c);return o==null?"":o.toString();}
        boolean valid(){if(id.getText().isBlank()||nama.getText().isBlank()||tempat.getText().isBlank()||lahir.getText().isBlank()||alamat.getText().isBlank()||hp.getText().isBlank()||daftar.getText().isBlank()){JOptionPane.showMessageDialog(this,"Semua field wajib kecuali email.");return false;}try{Date.valueOf(lahir.getText().trim());Date.valueOf(daftar.getText().trim());}catch(Exception e){JOptionPane.showMessageDialog(this,"Format tanggal harus YYYY-MM-DD.");return false;}return true;}
        void save(boolean update){
            if(!valid())return;
            String sql=update?"UPDATE anggota SET nama_lengkap=?,jenis_kelamin=?,tempat_lahir=?,tanggal_lahir=?,alamat=?,no_hp=?,email=?,tanggal_daftar=?,status=? WHERE id_anggota=?":
              "INSERT INTO anggota(nama_lengkap,jenis_kelamin,tempat_lahir,tanggal_lahir,alamat,no_hp,email,tanggal_daftar,status,id_anggota) VALUES(?,?,?,?,?,?,?,?,?,?)";
            try(PreparedStatement ps=db().prepareStatement(sql)){
                ps.setString(1,nama.getText().trim());ps.setString(2,jk.getSelectedItem().toString());ps.setString(3,tempat.getText().trim());ps.setDate(4,Date.valueOf(lahir.getText().trim()));ps.setString(5,alamat.getText().trim());ps.setString(6,hp.getText().trim());ps.setString(7,email.getText().trim());ps.setDate(8,Date.valueOf(daftar.getText().trim()));ps.setString(9,status.getSelectedItem().toString());ps.setString(10,id.getText().trim());
                ps.executeUpdate();JOptionPane.showMessageDialog(this,update?"Data berhasil diubah.":"Data berhasil disimpan.");clear();load("");
            }catch(SQLException ex){error(this,ex);}
        }
        void delete(){if(id.getText().isBlank()){JOptionPane.showMessageDialog(this,"Pilih data yang akan dihapus.");return;}if(JOptionPane.showConfirmDialog(this,"Hapus anggota "+id.getText()+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){try(PreparedStatement ps=db().prepareStatement("DELETE FROM anggota WHERE id_anggota=?")){ps.setString(1,id.getText());ps.executeUpdate();clear();load("");}catch(SQLException ex){error(this,ex);}}}
        void clear(){id.setEditable(true);id.setText("");nama.setText("");jk.setSelectedIndex(0);tempat.setText("");lahir.setText("2000-01-01");alamat.setText("");hp.setText("");email.setText("");daftar.setText(LocalDate.now().toString());status.setSelectedIndex(0);table.clearSelection();}
        void report(){try{String path="src/main/resources/reports/anggota.jrxml";JasperReport jr=JasperCompileManager.compileReport(path);JasperPrint jp=JasperFillManager.fillReport(jr,new HashMap<>(),db());JasperViewer.viewReport(jp,false);}catch(Exception ex){JOptionPane.showMessageDialog(this,"Gagal membuat laporan: "+ex.getMessage());}}
    }
    static void error(Component parent,Exception ex){JOptionPane.showMessageDialog(parent,"Terjadi kesalahan: "+ex.getMessage(),"Kesalahan",JOptionPane.ERROR_MESSAGE);}
}