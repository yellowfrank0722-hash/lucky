package com.farmersdelight.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.*;

import java.util.*;

/** Vanilla-client Farmer's Delight-inspired implementation for Paper. */
public final class FarmersDelightPlugin extends JavaPlugin implements Listener, TabCompleter {
    private NamespacedKey idKey;
    private final Map<String, ItemStack> items = new LinkedHashMap<>();
    private final Map<String, Recipe> recipes = new LinkedHashMap<>();
    private final Map<String, String> crops = new HashMap<>();
    private static final String POT = "Farmer's Delight | 요리 냄비";
    private static final String BOARD = "Farmer's Delight | 도마";
    private static final String MENU_PREFIX = "Farmer's Delight | 아이템 도감 | ";
    private static final int[] MENU_SLOTS = buildMenuSlots();
    private static final int[] POT_INPUT = {0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17};

    @Override public void onEnable() {
        if (Runtime.version().feature() < 25) { getLogger().severe("Java 25 이상이 필요합니다."); getServer().getPluginManager().disablePlugin(this); return; }
        idKey = new NamespacedKey(this, "fd_item");
        registerItems(); registerRecipes(); loadCrops();
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("fd")).setTabCompleter(this);
        getLogger().info("Farmer's Delight 확장 플러그인이 활성화되었습니다.");
    }
    @Override public void onDisable() { saveCrops(); }

    private void define(String id, Material mat, String name, String description, int hunger, float saturation) {
        ItemStack stack = new ItemStack(mat); ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(name, NamedTextColor.GOLD));
        meta.lore(List.of(Component.text(description, NamedTextColor.GRAY), Component.text("Farmer's Delight", NamedTextColor.DARK_GREEN)));
        meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
        stack.setItemMeta(meta); items.put(id, stack);
    }
    private void registerItems() {
        define("cabbage",Material.KELP,"양배추","신선한 채소",0,0);
        define("tomato",Material.RED_DYE,"토마토","잘 익은 토마토",0,0);
        define("onion",Material.BROWN_DYE,"양파","향긋한 양파",0,0);
        define("rice",Material.WHEAT,"쌀","도정한 쌀",0,0);
        define("rice_panicle",Material.WHEAT_SEEDS,"벼 씨앗","논에서 재배할 수 있습니다",0,0);
        define("cabbage_seeds",Material.MELON_SEEDS,"양배추 씨앗","농지에 심으세요",0,0);
        define("tomato_seeds",Material.PUMPKIN_SEEDS,"토마토 씨앗","농지에 심으세요",0,0);
        define("onion_seeds",Material.BEETROOT_SEEDS,"양파 씨앗","농지에 심으세요",0,0);
        define("raw_pasta",Material.STRING,"생 파스타","밀가루 반죽으로 만든 면",0,0);
        define("wheat_dough",Material.BREAD,"밀가루 반죽","요리의 기본 재료",0,0);
        define("cooked_rice",Material.COOKED_RABBIT,"밥","따뜻하게 지은 밥",5,0.6f);
        define("cabbage_leaf",Material.KELP,"양배추 잎","손질한 양배추",0,0);
        define("tomato_sauce",Material.MUSHROOM_STEW,"토마토 소스","진한 토마토 소스",0,0);
        define("mixed_salad",Material.RABBIT_STEW,"모둠 샐러드","신선한 채소 샐러드",7,0.8f);
        define("cabbage_rolls",Material.COOKED_BEEF,"양배추말이","든든한 고기 양배추말이",10,1.0f);
        define("tomato_soup",Material.MUSHROOM_STEW,"토마토 수프","따뜻한 토마토 수프",8,0.8f);
        define("chicken_soup",Material.BEETROOT_SOUP,"닭고기 수프","영양 가득한 수프",9,0.9f);
        define("chicken_rice",Material.COOKED_CHICKEN,"치킨 라이스","밥과 닭고기 요리",10,1.0f);
        define("hearty_stew",Material.SUSPICIOUS_STEW,"든든한 스튜","채소를 듬뿍 넣은 스튜",12,1.2f);
        define("vegetable_noodles",Material.RABBIT_STEW,"채소 국수","채소를 곁들인 국수",9,0.9f);
        define("stuffed_potato",Material.BAKED_POTATO,"속을 채운 감자","고소한 감자 요리",8,0.8f);
        define("fruit_salad",Material.APPLE,"과일 샐러드","달콤한 과일 한 그릇",6,0.7f);
        define("grilled_salmon_plate",Material.COOKED_SALMON,"연어 구이 정식","연어와 채소 한 접시",11,1.1f);
        define("pumpkin_soup",Material.PUMPKIN_PIE,"호박 수프","부드러운 호박 수프",8,0.8f);
        define("beef_stew",Material.COOKED_BEEF,"소고기 스튜","진한 소고기 스튜",12,1.2f);
        define("fried_egg",Material.COOKED_COD,"달걀 요리","고소하게 익힌 달걀",5,0.6f);
        define("bacon",Material.PORKCHOP,"베이컨","훈제 전 베이컨",0,0);
        define("cooked_bacon",Material.COOKED_PORKCHOP,"구운 베이컨","바삭하게 구운 베이컨",6,0.7f);
        define("minced_beef",Material.RABBIT_HIDE,"다진 소고기","요리용으로 다진 고기",0,0);
        define("beef_patty",Material.COOKED_BEEF,"소고기 패티","구운 패티",7,0.8f);
        define("chicken_cuts",Material.CHICKEN,"닭고기 살점","손질한 닭고기",0,0);
        define("cooked_chicken_cuts",Material.COOKED_CHICKEN,"익힌 닭고기 살점","먹기 좋게 익힌 닭고기",6,0.7f);
        define("cod_slice",Material.COD,"대구 살점","손질한 대구",0,0);
        define("salmon_slice",Material.SALMON,"연어 살점","손질한 연어",0,0);
        define("dumplings",Material.BREAD,"만두","속을 채운 만두",8,0.8f);
        define("egg_sandwich",Material.BREAD,"달걀 샌드위치","달걀을 넣은 샌드위치",8,0.8f);
        define("chicken_sandwich",Material.BREAD,"닭고기 샌드위치","닭고기를 넣은 샌드위치",10,1.0f);
        define("hamburger",Material.COOKED_BEEF,"햄버거","든든한 햄버거",12,1.2f);
        define("bacon_sandwich",Material.BREAD,"베이컨 샌드위치","베이컨 샌드위치",10,1.0f);
        define("mutton_wrap",Material.COOKED_MUTTON,"양고기 랩","양고기를 채운 랩",9,0.9f);
        define("fried_rice",Material.COOKED_RABBIT,"볶음밥","채소와 함께 볶은 밥",10,1.0f);
        define("vegetable_soup",Material.BEETROOT_SOUP,"야채 수프","채소를 넣은 따뜻한 수프",8,0.8f);
        define("fish_stew",Material.RABBIT_STEW,"생선 스튜","생선이 들어간 스튜",10,1.0f);
        define("noodle_soup",Material.RABBIT_STEW,"국수 수프","따뜻한 국수 수프",9,0.9f);
        define("ratatouille",Material.BEETROOT_SOUP,"라따뚜이","채소를 층층이 익힌 요리",10,1.0f);
        define("steak_and_potatoes",Material.COOKED_BEEF,"스테이크와 감자","든든한 한 접시",12,1.2f);
        define("pasta_with_meatballs",Material.RABBIT_STEW,"미트볼 파스타","미트볼을 곁들인 파스타",12,1.2f);
        define("apple_pie_slice",Material.PUMPKIN_PIE,"사과 파이 조각","달콤한 사과 파이",7,0.8f);
        define("sweet_berry_cookie",Material.COOKIE,"달콤한 열매 쿠키","달콤한 열매를 넣은 쿠키",3,0.4f);
        define("honey_cookie",Material.COOKIE,"꿀 쿠키","꿀을 넣은 쿠키",3,0.4f);
        define("melon_popsicle",Material.SWEET_BERRIES,"멜론 아이스바","시원한 과일 간식",4,0.5f);
        define("glow_berry_custard",Material.SUSPICIOUS_STEW,"발광 열매 커스터드","부드러운 디저트",6,0.7f);
    }
    private ItemStack item(String id, int amount) { ItemStack s=items.getOrDefault(id,items.get("cabbage")).clone(); s.setAmount(Math.max(1,Math.min(64,amount))); return s; }
    private String id(ItemStack s) { if(s==null||!s.hasItemMeta())return ""; return s.getItemMeta().getPersistentDataContainer().getOrDefault(idKey,PersistentDataType.STRING,""); }
    private ItemStack button(Material m,String name,String lore) { ItemStack s=new ItemStack(m); ItemMeta x=s.getItemMeta(); x.displayName(Component.text(name,NamedTextColor.GREEN)); x.lore(List.of(Component.text(lore,NamedTextColor.GRAY))); s.setItemMeta(x); return s; }

    private record Recipe(Map<String,Integer> ingredients, String result, boolean cutting) {}
    private void recipe(String result, boolean cutting, Object... pairs) { Map<String,Integer> m=new LinkedHashMap<>(); for(int i=0;i<pairs.length;i+=2)m.put((String)pairs[i],(Integer)pairs[i+1]); recipes.put(result,new Recipe(m,result,cutting)); }
    private void registerRecipes() {
        recipe("cooked_rice",false,"rice",1);
        recipe("tomato_sauce",false,"tomato",2,"onion",1);
        recipe("tomato_soup",false,"tomato",2,"onion",1,"vanilla:BOWL",1);
        recipe("chicken_soup",false,"vanilla:COOKED_CHICKEN",1,"cabbage",1,"vanilla:BOWL",1);
        recipe("chicken_rice",false,"rice",1,"vanilla:COOKED_CHICKEN",1);
        recipe("hearty_stew",false,"cabbage",1,"tomato",1,"onion",1,"vanilla:BOWL",1);
        recipe("vegetable_noodles",false,"raw_pasta",1,"cabbage",1,"onion",1,"vanilla:BOWL",1);
        recipe("beef_stew",false,"vanilla:COOKED_BEEF",1,"cabbage",1,"vanilla:BOWL",1);
        recipe("pumpkin_soup",false,"vanilla:PUMPKIN",2,"vanilla:BOWL",1);
        recipe("cabbage_rolls",true,"cabbage",1,"vanilla:COOKED_BEEF",1);
        recipe("mixed_salad",true,"cabbage",1,"tomato",1,"onion",1);
        recipe("fruit_salad",true,"vanilla:APPLE",1,"vanilla:SWEET_BERRIES",1);
        recipe("stuffed_potato",true,"vanilla:BAKED_POTATO",1,"vanilla:COOKED_BEEF",1);
        recipe("grilled_salmon_plate",true,"vanilla:COOKED_SALMON",1,"cabbage",1);
        recipe("fried_egg",true,"vanilla:EGG",1);
        recipe("raw_pasta",true,"wheat_dough",1);
        recipe("fried_rice",false,"cooked_rice",1,"vanilla:EGG",1,"onion",1);
        recipe("vegetable_soup",false,"cabbage",1,"tomato",1,"onion",1,"vanilla:BOWL",1);
        recipe("fish_stew",false,"vanilla:COOKED_COD",1,"cabbage",1,"vanilla:BOWL",1);
        recipe("noodle_soup",false,"raw_pasta",1,"tomato",1,"vanilla:BOWL",1);
        recipe("ratatouille",false,"cabbage",1,"tomato",2,"onion",1);
        recipe("steak_and_potatoes",false,"vanilla:COOKED_BEEF",1,"vanilla:BAKED_POTATO",1);
        recipe("pasta_with_meatballs",false,"raw_pasta",1,"minced_beef",1,"tomato_sauce",1);
        recipe("dumplings",true,"wheat_dough",1,"vanilla:COOKED_PORKCHOP",1);
        recipe("egg_sandwich",true,"vanilla:BREAD",1,"fried_egg",1);
        recipe("chicken_sandwich",true,"vanilla:BREAD",1,"vanilla:COOKED_CHICKEN",1,"cabbage_leaf",1);
        recipe("hamburger",true,"wheat_dough",1,"beef_patty",1,"cabbage_leaf",1);
        recipe("bacon_sandwich",true,"vanilla:BREAD",1,"cooked_bacon",1);
        recipe("mutton_wrap",true,"wheat_dough",1,"vanilla:COOKED_MUTTON",1,"cabbage_leaf",1);
        recipe("sweet_berry_cookie",true,"vanilla:WHEAT",1,"vanilla:SWEET_BERRIES",1);
        recipe("honey_cookie",true,"vanilla:WHEAT",1,"vanilla:HONEY_BOTTLE",1);
        recipe("apple_pie_slice",true,"vanilla:APPLE",1,"vanilla:WHEAT",1);
    }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] a) {
        if(a.length==0||a[0].equalsIgnoreCase("help")){ sender.sendMessage("§6/fd menu §7- 아이템 메뉴 열기"); sender.sendMessage("§6/fd give <all|아이템ID> [수량] §7- 아이템 지급"); sender.sendMessage("§6/fd recipes §7- 레시피 목록"); sender.sendMessage("§7농지에 씨앗을 심고, 가마솥을 우클릭해 요리하세요. 제작대는 도마 메뉴입니다."); return true; }
        if(a[0].equalsIgnoreCase("menu")) { if(!(sender instanceof Player p)){ sender.sendMessage("플레이어만 사용할 수 있습니다."); return true; } openMenu(p, 0); return true; }
        if(a[0].equalsIgnoreCase("recipes")){ for(Recipe r:recipes.values())sender.sendMessage("§e"+r.result+" §7← "+r.ingredients); return true; }
        if(!(sender instanceof Player p)){sender.sendMessage("플레이어만 사용할 수 있습니다.");return true;}
        if(!p.hasPermission("farmersdelight.admin")){p.sendMessage("§c권한이 없습니다.");return true;}
        if(a[0].equalsIgnoreCase("give")&&a.length>=2){int n=1; if(a.length>2)try{n=Integer.parseInt(a[2]);}catch(Exception ignored){} n=Math.max(1,Math.min(64,n)); if(a[1].equalsIgnoreCase("all")){for(String k:items.keySet())p.getInventory().addItem(item(k,n));}else if(items.containsKey(a[1]))p.getInventory().addItem(item(a[1],n));else{p.sendMessage("§c없는 아이템 ID입니다. /fd help");return true;} p.sendMessage("§a아이템을 지급했습니다.");return true;}
        p.sendMessage("§e/fd help"); return true;
    }
    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){ if(args.length==1)return List.of("menu","help","give","recipes"); if(args.length==2&&args[0].equalsIgnoreCase("give")){List<String> l=new ArrayList<>(items.keySet());l.add("all");return l;}return Collections.emptyList(); }

    private static int[] buildMenuSlots(){ int[] a=new int[45]; int n=0; for(int i=0;i<45;i++)a[n++]=i; return a; }
    private void openMenu(Player p,int page){
        List<String> ids=new ArrayList<>(items.keySet()); int pageSize=45; int pages=Math.max(1,(ids.size()+pageSize-1)/pageSize); page=Math.max(0,Math.min(page,pages-1));
        Inventory inv=Bukkit.createInventory(null,54,Component.text(MENU_PREFIX+(page+1)+"/"+pages));
        ItemStack filler=button(Material.GRAY_STAINED_GLASS_PANE," "," ");
        for(int i=45;i<54;i++)inv.setItem(i,filler.clone());
        int start=page*pageSize;
        for(int i=0;i<pageSize && start+i<ids.size();i++)inv.setItem(MENU_SLOTS[i],item(ids.get(start+i),1));
        if(page>0)inv.setItem(45,button(Material.ARROW,"이전 페이지","클릭하여 이전 아이템 보기"));
        inv.setItem(49,button(Material.BOOK,"Farmer's Delight 아이템 도감","아이템을 클릭하면 인벤토리에 지급됩니다. 총 "+ids.size()+"종"));
        if(page+1<pages)inv.setItem(53,button(Material.ARROW,"다음 페이지","클릭하여 다음 아이템 보기"));
        p.openInventory(inv);
    }
    private int menuPage(String title){ try{String x=title.substring(MENU_PREFIX.length());return Integer.parseInt(x.substring(0,x.indexOf('/')))-1;}catch(Exception ex){return 0;} }

    @EventHandler(ignoreCancelled=true) public void onPlant(PlayerInteractEvent e){ if(e.getAction()!=Action.RIGHT_CLICK_BLOCK||e.getClickedBlock()==null||e.getItem()==null)return; Block soil=e.getClickedBlock(); if(soil.getType()!=Material.FARMLAND)return; String seed=id(e.getItem()); String crop=switch(seed){case "cabbage_seeds"->"cabbage";case "tomato_seeds"->"tomato";case "onion_seeds"->"onion";case "rice_panicle"->"rice";default->"";}; if(crop.isEmpty())return; Block plant=soil.getRelative(0,1,0); if(!plant.getType().isAir())return; plant.setType(Material.WHEAT); Ageable age=(Ageable)plant.getBlockData();age.setAge(0);plant.setBlockData(age);crops.put(key(plant),crop);e.getItem().setAmount(e.getItem().getAmount()-1);e.setCancelled(true);e.getPlayer().sendMessage("§a"+crop+" 작물을 심었습니다!"); }
    @EventHandler(ignoreCancelled=true) public void onHarvest(BlockBreakEvent e){String crop=crops.get(key(e.getBlock()));if(crop==null)return; Block b=e.getBlock(); if(!(b.getBlockData() instanceof Ageable age)||age.getAge()<age.getMaximumAge()){e.setCancelled(true);e.getPlayer().sendMessage("§e아직 다 자라지 않았습니다.");return;} e.setDropItems(false);e.setExpToDrop(0);b.getWorld().dropItemNaturally(b.getLocation(),item(crop,1+new Random().nextInt(2)));String seed=switch(crop){case "cabbage"->"cabbage_seeds";case "tomato"->"tomato_seeds";case "onion"->"onion_seeds";default->"rice_panicle";};if(Math.random()<0.45)b.getWorld().dropItemNaturally(b.getLocation(),item(seed,1));crops.remove(key(b)); }
    private String key(Block b){return b.getWorld().getName()+":"+b.getX()+":"+b.getY()+":"+b.getZ();}
    private void loadCrops(){for(String k:getConfig().getStringList("crops")){String[] p=k.split("\\|",2);if(p.length==2)crops.put(p[0],p[1]);}}
    private void saveCrops(){List<String> l=new ArrayList<>();crops.forEach((k,v)->l.add(k+"|"+v));getConfig().set("crops",l);saveConfig();}

    @EventHandler(ignoreCancelled=true) public void onStation(PlayerInteractEvent e){if(e.getAction()!=Action.RIGHT_CLICK_BLOCK||e.getClickedBlock()==null)return;Material m=e.getClickedBlock().getType();if(m==Material.CAULDRON||m==Material.WATER_CAULDRON||m==Material.LAVA_CAULDRON){e.setCancelled(true);openPot(e.getPlayer());}else if(m==Material.CRAFTING_TABLE){e.setCancelled(true);openBoard(e.getPlayer());}}
    private void openPot(Player p){Inventory inv=Bukkit.createInventory(null,27,Component.text(POT));inv.setItem(22,button(Material.FLINT_AND_STEEL,"요리 시작","재료를 1~18번 칸에 넣으세요"));inv.setItem(26,button(Material.BOWL,"완성 음식","요리 결과"));p.openInventory(inv);}
    private void openBoard(Player p){Inventory inv=Bukkit.createInventory(null,27,Component.text(BOARD));inv.setItem(13,button(Material.SHEARS,"손질 / 조합","재료를 0~8번 칸에 넣고 누르세요"));inv.setItem(22,button(Material.PAPER,"도마 제작","레시피에 맞는 재료를 넣으세요"));inv.setItem(26,button(Material.BOWL,"완성 음식","제작 결과"));p.openInventory(inv);}
    private boolean isTitle(InventoryView v,String title){return Plain(v.title()).equals(title);}
    private String Plain(Component c){return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c);}
    @EventHandler public void onClick(InventoryClickEvent e){String title=Plain(e.getView().title());
        if(title.startsWith(MENU_PREFIX)){ e.setCancelled(true); int raw=e.getRawSlot(); if(raw<0||raw>=e.getView().getTopInventory().getSize())return; Player p=(Player)e.getWhoClicked(); int page=menuPage(title); if(raw==45){openMenu(p,page-1);return;} if(raw==53){openMenu(p,page+1);return;} ItemStack clicked=e.getCurrentItem(); String itemId=id(clicked); if(!itemId.isEmpty()){Map<Integer,ItemStack> left=p.getInventory().addItem(item(itemId,1)); for(ItemStack rest:left.values())p.getWorld().dropItemNaturally(p.getLocation(),rest); p.sendMessage("§aFarmer's Delight 아이템을 받았습니다: §f"+itemId);} return; }
        boolean pot=title.equals(POT);boolean board=title.equals(BOARD); if(!pot&&!board)return;int raw=e.getRawSlot();if(raw<0)return;if(e.isShiftClick()){e.setCancelled(true);return;}
        if(raw==26||(raw==22)||(board&&raw==13)){e.setCancelled(true);if(raw==26){ItemStack out=e.getInventory().getItem(26);if(!id(out).isEmpty()){e.getWhoClicked().getInventory().addItem(out.clone());e.getInventory().setItem(26,button(Material.BOWL,"완성 음식","요리 결과"));}}else {craft(e.getInventory(),board); }return;}
        int max=pot?18:9;if(raw>=max&&raw<27)e.setCancelled(true);
    }
    private void craft(Inventory inv,boolean board){Map<String,Integer> have=new HashMap<>();int max=board?9:18;for(int i=0;i<max;i++){ItemStack s=inv.getItem(i);if(s==null||s.getType().isAir())continue;String k=id(s);if(k.isEmpty())k="vanilla:"+s.getType().name();have.merge(k,s.getAmount(),Integer::sum);}Recipe found=null;for(Recipe r:recipes.values())if(r.cutting==board&&matches(have,r.ingredients)){found=r;break;}if(found==null){return;}consumeExact(inv,max,found.ingredients);inv.setItem(26,item(found.result,1));}
    private boolean matches(Map<String,Integer> have,Map<String,Integer> need){for(var en:need.entrySet())if(have.getOrDefault(en.getKey(),0)<en.getValue())return false;return true;}
    private void consumeExact(Inventory inv,int max,Map<String,Integer> need){Map<String,Integer> left=new HashMap<>(need);for(int i=0;i<max;i++){ItemStack s=inv.getItem(i);if(s==null||s.getType().isAir())continue;String k=id(s);if(k.isEmpty())k="vanilla:"+s.getType().name();int n=left.getOrDefault(k,0);if(n<=0)continue;int take=Math.min(n,s.getAmount());s.setAmount(s.getAmount()-take);if(s.getAmount()<=0)inv.setItem(i,null);left.put(k,n-take);}}

    @EventHandler public void onStationClose(InventoryCloseEvent e){
        String title=Plain(e.getView().title()); boolean pot=title.equals(POT); boolean board=title.equals(BOARD); if(!pot&&!board)return;
        int max=pot?18:9; for(int i=0;i<max;i++){ItemStack stack=e.getInventory().getItem(i); if(stack==null||stack.getType().isAir())continue;
            Map<Integer,ItemStack> left=e.getPlayer().getInventory().addItem(stack); for(ItemStack rest:left.values())e.getPlayer().getWorld().dropItemNaturally(e.getPlayer().getLocation(),rest); e.getInventory().setItem(i,null); }
    }

    @EventHandler public void onEat(PlayerItemConsumeEvent e){String k=id(e.getItem());Player p=e.getPlayer();switch(k){case "cabbage_rolls"->p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,160,0));case "tomato_soup"->p.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION,40,0));case "chicken_rice"->p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION,900,0));case "hearty_stew","beef_stew"->p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,400,0));case "mixed_salad","fruit_salad"->p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,300,0));case "chicken_soup"->p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,100,0));}}
}
