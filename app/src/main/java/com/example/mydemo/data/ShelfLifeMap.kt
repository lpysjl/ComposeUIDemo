package com.example.mydemo.data

/**
 * 家庭常用物品的本地保质期推荐表（单位：天）。
 *
 * 当云端识别 / 推荐不可用时作为兜底。键使用小写英文，匹配 ML Kit Image Labeling
 * 默认模型返回的英文标签；并对常见类别提供宽泛兜底。
 */
object ShelfLifeMap {

    private val table: Map<String, Int> = mapOf(
        // 水果
        "apple" to 14,
        "banana" to 7,
        "orange" to 14,
        "lemon" to 21,
        "pear" to 10,
        "grape" to 7,
        "strawberry" to 5,
        "watermelon" to 7,
        "pineapple" to 5,
        "mango" to 7,
        "peach" to 5,
        "kiwi" to 14,
        "cherry" to 5,
        "blueberry" to 7,
        "fruit" to 10,

        // 蔬菜
        "tomato" to 7,
        "potato" to 30,
        "carrot" to 21,
        "onion" to 30,
        "garlic" to 60,
        "ginger" to 30,
        "cucumber" to 7,
        "lettuce" to 5,
        "cabbage" to 14,
        "broccoli" to 7,
        "pepper" to 10,
        "bell pepper" to 10,
        "spinach" to 5,
        "mushroom" to 5,
        "corn" to 5,
        "eggplant" to 7,
        "vegetable" to 7,

        // 蛋奶豆制品
        "egg" to 30,
        "milk" to 7,
        "yogurt" to 14,
        "cheese" to 21,
        "butter" to 60,
        "tofu" to 5,
        "soy milk" to 7,

        // 肉禽水产
        "meat" to 3,
        "beef" to 3,
        "pork" to 3,
        "chicken" to 3,
        "lamb" to 3,
        "fish" to 2,
        "salmon" to 2,
        "shrimp" to 2,
        "seafood" to 2,
        "sausage" to 14,
        "ham" to 14,
        "bacon" to 14,

        // 主食/烘焙
        "bread" to 5,
        "rice" to 365,
        "noodle" to 365,
        "pasta" to 365,
        "flour" to 365,
        "cake" to 5,
        "cookie" to 60,
        "biscuit" to 60,

        // 饮料/调味
        "water" to 365,
        "juice" to 14,
        "soda" to 365,
        "beverage" to 90,
        "drink" to 90,
        "beer" to 180,
        "wine" to 365,
        "coffee" to 180,
        "tea" to 365,
        "sauce" to 180,
        "oil" to 540,
        "salt" to 1825,
        "sugar" to 1825,
        "honey" to 1825,
        "jam" to 365,
        "chocolate" to 365,
        "candy" to 365,
        "snack" to 90,
        "snack food" to 90,

        // 兜底大类
        "food" to 14,
        "produce" to 10,
        "dairy" to 7,
        "bottle" to 180,
        "can" to 365,
        "package" to 90,
        "box" to 90,
    )

    /** 默认兜底天数。 */
    const val DEFAULT_DAYS: Int = 14

    /**
     * 根据识别标签返回推荐保质期天数。
     * 会做小写、去空格、单复数（去尾 s）等容错匹配。
     */
    fun lookup(label: String?): Int {
        if (label.isNullOrBlank()) return DEFAULT_DAYS
        val key = label.trim().lowercase()
        table[key]?.let { return it }
        if (key.endsWith("s")) table[key.dropLast(1)]?.let { return it }
        // 包含匹配兜底
        for ((k, v) in table) {
            if (key.contains(k) || k.contains(key)) return v
        }
        return DEFAULT_DAYS
    }
}
