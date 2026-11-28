package com.g11k.corrida.edu;

/**
 * The raw vocabulary: "portuguese|english|spanish|picture" per word, easiest first. A picture "#7" is a digit (numbers).
 * Words stay within 9 letters in English and Spanish so they fit on a lane. No picture means only the older profiles get it.
 */
final class WordLists {
    private WordLists() {
    }

    static String[] rows(Theme t) {
        switch (t) {
            case CAR: return CAR;
            case ROAD: return ROAD;
            case FOOD: return FOOD;
            case ANIMALS: return ANIMALS;
            case COLORS: return COLORS;
            case NUMBERS: return NUMBERS;
            case PLACES: return PLACES;
            default: return WEATHER;
        }
    }

    private static final String[] CAR = {
        "carro|car|coche|car", "ônibus|bus|autobús|bus", "caminhão|truck|camión|truck", "bicicleta|bike|bici|bike",
        "avião|plane|avión|plane", "barco|boat|barco|boat", "trem|train|tren|train", "roda|wheel|rueda|wheel",
        "chave|key|llave|key", "motor|engine|motor", "porta|door|puerta", "janela|window|ventana", "farol|light|faro",
        "freio|brake|freno", "buzina|horn|bocina", "bateria|battery|batería", "gasolina|fuel|gasolina",
        "espelho|mirror|espejo", "banco|seat|asiento", "cinto|belt|cinturón"};

    private static final String[] ROAD = {
        "estrada|road|camino", "rua|street|calle", "ponte|bridge|puente|bridge", "túnel|tunnel|túnel|tunnel",
        "cone|cone|cono|cone", "mapa|map|mapa|map", "curva|curve|curva", "pare|stop|alto", "faixa|lane|carril",
        "reta|straight|recta", "subida|hill|cuesta", "buraco|hole|bache", "esquina|corner|esquina", "calçada|sidewalk|acera",
        "pedágio|toll|peaje", "polícia|police|policía", "cruzamento|crossing|cruce", "velocidade|speed|velocidad",
        "rodovia|highway|autopista", "placa|sign|señal|sign"};

    private static final String[] FOOD = {
        "maçã|apple|manzana|apple", "pão|bread|pan|bread", "leite|milk|leche|milk", "ovo|egg|huevo|egg",
        "banana|banana|plátano|banana", "queijo|cheese|queso|cheese", "bolo|cake|pastel|cake", "água|water|agua|water",
        "suco|juice|jugo|juice", "laranja|orange|naranja|orange", "uva|grapes|uvas|grapes", "tomate|tomato|tomate|tomato",
        "batata|potato|papa|potato", "pizza|pizza|pizza|pizza", "café|coffee|café|coffee", "sorvete|ice cream|helado|icecream",
        "arroz|rice|arroz", "carne|meat|carne", "frango|chicken|pollo", "sopa|soup|sopa", "sal|salt|sal", "açúcar|sugar|azúcar"};

    private static final String[] ANIMALS = {
        "cachorro|dog|perro|dog", "gato|cat|gato|cat", "pássaro|bird|pájaro|bird", "peixe|fish|pez|fish",
        "vaca|cow|vaca|cow", "porco|pig|cerdo|pig", "pato|duck|pato|duck", "coelho|rabbit|conejo|rabbit",
        "leão|lion|león|lion", "macaco|monkey|mono|monkey", "sapo|frog|rana|frog", "urso|bear|oso|bear",
        "ovelha|sheep|oveja|sheep", "tigre|tiger|tigre|tiger", "elefante|elephant|elefante|elephant", "cavalo|horse|caballo|horse",
        "cobra|snake|serpiente", "abelha|bee|abeja", "girafa|giraffe|jirafa", "tartaruga|turtle|tortuga"};

    private static final String[] COLORS = {
        "vermelho|red|rojo|color_red", "azul|blue|azul|color_blue", "verde|green|verde|color_green",
        "amarelo|yellow|amarillo|color_yellow", "laranja|orange|naranja|color_orange", "roxo|purple|morado|color_purple",
        "rosa|pink|rosado|color_pink", "marrom|brown|marrón|color_brown", "preto|black|negro|color_black",
        "branco|white|blanco|color_white", "cinza|gray|gris|color_gray", "dourado|gold|dorado|color_gold",
        "prata|silver|plateado|color_silver", "violeta|violet|violeta|color_violet", "claro|light|claro", "escuro|dark|oscuro"};

    private static final String[] NUMBERS = {
        "um|one|uno|#1", "dois|two|dos|#2", "três|three|tres|#3", "quatro|four|cuatro|#4", "cinco|five|cinco|#5",
        "seis|six|seis|#6", "sete|seven|siete|#7", "oito|eight|ocho|#8", "nove|nine|nueve|#9", "dez|ten|diez|#10",
        "onze|eleven|once|#11", "doze|twelve|doce|#12", "treze|thirteen|trece|#13", "catorze|fourteen|catorce|#14",
        "quinze|fifteen|quince|#15", "vinte|twenty|veinte|#20"};

    private static final String[] PLACES = {
        "casa|house|casa|house", "escola|school|escuela|school", "praia|beach|playa|beach", "montanha|mountain|montaña|mountain",
        "cidade|city|ciudad|city", "castelo|castle|castillo|castle", "lago|lake|lago|lake", "parque|park|parque",
        "loja|shop|tienda", "mercado|market|mercado", "hospital|hospital|hospital", "hotel|hotel|hotel", "rio|river|río",
        "floresta|forest|bosque", "deserto|desert|desierto", "ilha|island|isla", "campo|field|campo", "museu|museum|museo",
        "estádio|stadium|estadio", "fazenda|farm|granja"};

    private static final String[] WEATHER = {
        "sol|sun|sol|sun", "chuva|rain|lluvia|rain", "nuvem|cloud|nube|cloud", "neve|snow|nieve|snow", "vento|wind|viento|wind",
        "lua|moon|luna|moon", "estrela|star|estrella|star", "gelo|ice|hielo|ice", "névoa|fog|niebla|fog",
        "trovão|thunder|trueno|bolt", "arco-íris|rainbow|arcoíris|rainbow", "frio|cold|frío", "calor|heat|calor", "céu|sky|cielo",
        "dia|day|día", "noite|night|noche", "tempestade|storm|tormenta", "granizo|hail|granizo", "brisa|breeze|brisa"};
}
