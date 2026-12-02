import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // C — Create: cadastra um produto novo
    public void inserir(Produto p) throws SQLException {
        String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getEstoque());

            ps.executeUpdate();
        }
    }

    // R — Read: consulta todos os produtos
    public List<Produto> listar() throws SQLException {
        List<Produto> lista = new ArrayList<>();

        String sql = "SELECT id, codigo, descricao, preco, estoque "
                   + "FROM produto ORDER BY codigo";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Produto p = new Produto(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("descricao"),
                    rs.getDouble("preco"),
                    rs.getInt("estoque")
                );

                lista.add(p);
            }
        }

        return lista;
    }

    // U — Update: altera um produto
    public int atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ? "
                   + "WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getId());

            return ps.executeUpdate();
        }
    }

    // D — Delete: exclui um produto
    public int excluir(int id) throws SQLException {
        String sql = "DELETE FROM produto WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate();
        }
    }

    // Desafio 1 — busca um produto pelo código
    public Produto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                   + "FROM produto WHERE codigo = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                    );
                }
            }
        }

        return null;
    }

    // Desafio 2 — lista produtos com estoque abaixo do limite
    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {
        List<Produto> lista = new ArrayList<>();

        String sql = "SELECT id, codigo, descricao, preco, estoque "
                   + "FROM produto WHERE estoque < ? "
                   + "ORDER BY estoque ASC, codigo ASC";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto p = new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                    );
                    lista.add(p);
                }
            }
        }

        return lista;
    }

    // Desafio 3 — calcula o valor total do estoque
    public double valorTotalEstoque() throws SQLException {
        String sql = "SELECT SUM(preco * estoque) AS valor_total FROM produto";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("valor_total");
            }
        }

        return 0.0;
    }
}
