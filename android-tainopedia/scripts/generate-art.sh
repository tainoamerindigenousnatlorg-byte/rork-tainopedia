#!/usr/bin/env bash
# Draws TAINOPEDIA's illustrations and photos, then writes compact WebP files into the app.
# Run from the repo root.
set -u
OUT="${TMPDIR:-/tmp}/art"; RES=android-tainopedia/app/src/main/res/drawable-nodpi
mkdir -p "$OUT" "$RES"
E="Hand-painted natural history gouache and ink illustration, museum plate style, earthy clay browns and tropical greens, soft morning light, single centered subject filling the frame, a few tropical leaves at the base, transparent background, no text, no people."
P="Photorealistic landscape photograph, rich natural color, soft morning light, no people, no text, no buildings."
C="Hand-painted gouache illustration of a generic invented college building framed by trees, soft sky, warm ivory tones, no text, no logo, no people, not any real campus."
job(){ name=$1; ratio=$2; prompt=$3; w=$4; shift 4
  [ -s "$OUT/$name.png" ] || rork ai image "$prompt" --aspect-ratio "$ratio" -o "$OUT/$name.png" "$@" || rork ai image "$prompt" --aspect-ratio "$ratio" -o "$OUT/$name.png" "$@" || return 1
  ffmpeg -v error -y -i "$OUT/$name.png" -vf "scale=$w:-1" -c:v libwebp -quality 86 "$RES/$name.webp"; }
J=(); run(){ job "$@" & while [ "$(jobs -rp | wc -l)" -ge 6 ]; do wait -n; done; }
run emblem_bohio 1:1 "$E Subject: a traditional Caribbean bohio house, round palm-thatched roof and wooden pole walls, palms behind." 480 --transparent
run emblem_stone 1:1 "$E Subject: a large mossy river boulder with one simple carved spiral, ferns around it." 480 --transparent
run emblem_pottery 1:1 "$E Subject: a round terracotta clay vessel with simple incised curved lines, leaves behind." 480 --transparent
run emblem_ceiba 1:1 "$E Subject: a mighty ceiba tree with wide crown and buttress roots." 480 --transparent
run emblem_book 1:1 "$E Subject: an open antique book with cream pages of blank ruled lines, green leaves rising behind." 480 --transparent
run emblem_gradcap 1:1 "$E Subject: a dark academic graduation cap with gold tassel on two stacked books, leaves behind." 480 --transparent
run emblem_harvest 1:1 "$E Subject: woven basket with yuca cassava roots, corn, sweet potato and peppers." 480 --transparent
run emblem_map 1:1 "$E Subject: an unrolled parchment nautical chart with abstract unlabeled islands and a small brass compass." 480 --transparent
run emblem_music 1:1 "$E Subject: a pair of gourd maracas beside a hollowed wooden log drum, leaves behind." 480 --transparent
run emblem_jewelry 1:1 "$E Subject: a necklace of shell, stone and seed beads laid in a circle on a leaf." 480 --transparent
run emblem_scroll 1:1 "$E Subject: a rolled parchment document with a plain green ribbon on a wooden desk, leaves behind." 480 --transparent
run photo_valley 16:9 "$P Lush green mountain valley in the central cordillera of Puerto Rico, winding river, large tropical tree branch framing upper left, blue sky. Darker green foliage in the lower left for overlaid text." 1600 --opaque
run photo_coast 16:9 "$P Caribbean bay with turquoise water, curved golden beach, palms at right, forested green mountains behind." 1600 --opaque
run photo_craft 16:9 "Photorealistic still life on dark wood in warm window light: handmade clay bowls, woven palm baskets, gourds and seed bead strands, green leaves, empty darker space at left, no people, no text." 1600 --opaque
run art_conuco 16:9 "Hand-painted gouache illustration of a Caribbean conuco garden: rounded earth mounds planted with cassava, palms and forest behind, soft sky fading to plain warm ivory on the left third, no people, no text." 1200 --opaque
run art_library 16:9 "Hand-painted gouache illustration: an open book resting on the roots of a huge ceiba tree at right, green Caribbean mountains and dark foliage at left leaving calm space for a title, no people, no text." 1600 --opaque
run campus_a 4:3 "$C Terracotta roofs, arcades, a small tower, palms." 420 --opaque
run campus_b 4:3 "$C Plain modern brick building with rows of windows, city trees." 420 --opaque
run campus_c 4:3 "$C Grey stone collegiate building, leafy trees." 420 --opaque
wait; ls -la "$RES"
