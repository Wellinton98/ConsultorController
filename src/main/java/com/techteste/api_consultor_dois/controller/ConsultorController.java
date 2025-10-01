package com.techteste.api_consultor_dois.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/api")
public class ConsultorController {
    
    // responsavel pelas estatisticas
    private static Map<String, Integer> contadores = new HashMap<>();
    // responsavel pelos historicos
    private static List<String> historico = new ArrayList<>();
    
    // iniciando os contadores das estatisticas
    static {
        contadores.put("cep", 0);
        contadores.put("fato-gato", 0);
        contadores.put("piada", 0);
    }
    
    @GetMapping("/")
    public String home() {
        return """
        <h1>Consultor APIS - Spring Boot</h1>
        <h2>Endpoints Disponíveis:</h2>
        <ul>
            <li><a href="/api/cep/01310100">/api/cep/{cep}</a> - Buscar CEP</li>
            <li><a href="/api/fato-gato">/api/fato-gato</a> - Fatos Gatos</li>
            <li><a href="/api/piada">/api/piada</a> - Piada</li>
            <li><a href="/api/estatisticas">/api/estatisticas</a> - Estatísticas</li>
        </ul>
        """;
    }
    
    // método responsavel reutilizado do ConsultorApi original
    private String fazerRequisicao(String urlString) throws IOException {
        URL url = new URL(urlString);
        
        HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
        conexao.setRequestMethod("GET");
        conexao.setRequestProperty("User-Agent", "Mozilla/5.0");
        
        BufferedReader leitor = new BufferedReader(
            new InputStreamReader(conexao.getInputStream())
        );
        
        StringBuilder resposta = new StringBuilder();

        String linha;

        while ((linha = leitor.readLine()) != null) {
            resposta.append(linha);
        }

        leitor.close();
        conexao.disconnect();
        
        return resposta.toString();
    }

    @GetMapping("/cep/{cep}")
    public String consultarCep(@PathVariable String sCep)
    {
        try 
        {
            String sUrl = "https://viacep.com.br/ws/" + sCep + "/json/";
            String sJsonResposta = fazerRequisicao(sUrl);

            String sLogradouro = extrairValorJSON(sJsonResposta, "logradouro");
            String sBairro     = extrairValorJSON(sJsonResposta, "bairro");
            String sLocalidade = extrairValorJSON(sJsonResposta, "localidade");
            String sUf         = extrairValorJSON(sJsonResposta, "uf");

            System.out.println();
            return String.format("""
                    - Consulta de CEP -
                       Logradouro: %s
                       Bairro: %s 
                       Localidade: %s
                       UF: %s
                    """, sLogradouro, sBairro, sLocalidade, sUf);
        }
        catch (Exception erro)
        {
            return "Aconteceu algum erro:" + erro.getMessage();
        }
    }

    @GetMapping("/fato-gato")
    public String consultarFatoGato()
    {
        try 
        {
            String sUrl = "https://catfact.ninja/fact";
            String sJsonResposta = fazerRequisicao(sUrl);

            String sFato = extrairValorJSON(sJsonResposta, "fact");

            // Atualiza estatísticas
            contadores.put("fato-gato", contadores.get("fato-gato") + 1);
            historico.add("Fato Gato: " + sFato);

            return String.format("""
                    - Fato de Gato -
                      Fato %s
                    """, sFato);
        }
        catch (Exception erro)
        {
            return "Aconteceu algum erro:" + erro.getMessage();
        }
    }
    public String getMethodName(@RequestParam String param) {
        return new String();
    }
    
    private String extrairValorJSON(String sJson, String sChave)
    {
        try {
            String sBusca = "\"" + sChave + "\":\"";
            int iInicio = sJson.indexOf(sBusca);

            if (iInicio == -1)
            {
                sBusca = "\"" + sChave + "\":";
                iInicio = sJson.indexOf(sBusca);
                if (iInicio == -1) {
                    return "Nao existe esse campo!";
                }

                iInicio += sBusca.length();
                int iFim = sJson.indexOf(",", iInicio);

                if (iFim == -1) {
                    iFim = sJson.indexOf("}", iInicio);
                }

                return sJson.substring(iInicio, iFim).trim();
            }

            iInicio += sBusca.length();
            int iFim = sJson.indexOf("\"",  iInicio);

            return sJson.substring(iInicio, iFim).trim();
            
        } catch (Exception error) 
        {
            return "Nao encontrado!";
        }
    }
}