package dev.crptoolkit;
import net.minecraft.client.gui.DrawContext;
import java.util.Map;
/** Original 8x8 pixel glyphs, drawn at native GUI resolution. */
final class PixelIcons {
 private static final Map<String,String[]> ART=Map.ofEntries(
 Map.entry("heart",new String[]{".##.##..","########","########",".######.","..####..","...##...","........","........"}),
 Map.entry("shield",new String[]{".######.",".#....#.",".#....#.",".#....#.","..#..#..","...##...","........","........"}),
 Map.entry("sword",new String[]{"......##",".....###","....##..","...##...","#.##....",".##.....","###.....","#......."}),
 Map.entry("swords",new String[]{"##....##",".##..##.","..####..","...##...","..####..",".##..##.","##....##","........"}),
 Map.entry("spark",new String[]{"...#....","...#..#.","..#.#...","##...##.","..#.#...","...#....","...#....","........"}),
 Map.entry("steps",new String[]{".##.....",".##..##.",".##..##.",".....##.",".##.....",".....##.","........","........"}),
 Map.entry("bolt",new String[]{"....##..","...##...","..##....",".#####..","...##...","..##....",".##.....","........"}),
 Map.entry("book",new String[]{"........","###.###.","#.###.#.","#..#..#.","#..#..#.","#######.","...#....","........"}),
 Map.entry("next",new String[]{".#...#..",".##..#..",".###.#..",".#### #.".replace(" ",""),".###.#..",".##..#..",".#...#..","........"}),
 Map.entry("pause",new String[]{"........",".##.##..",".##.##..",".##.##..",".##.##..",".##.##..","........","........"}),
 Map.entry("copy",new String[]{".####...",".#..#...",".#.####.",".#.#..#.",".###..#.","...#..#.","...####.","........"}));
 static void draw(DrawContext g,String name,int x,int y,int color){String[] rows=ART.get(name);if(rows==null)return;for(int r=0;r<rows.length;r++)for(int c=0;c<rows[r].length();c++)if(rows[r].charAt(c)=='#')g.fill(x+c,y+r,x+c+1,y+r+1,color);}
}
