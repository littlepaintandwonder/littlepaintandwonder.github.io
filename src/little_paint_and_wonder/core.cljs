(ns little-paint-and-wonder.core
  (:require [reagent.core :as r]
            [reagent.dom.client :as rdom]))

(def instagram-url "https://www.instagram.com/littlepaintandwonder?utm_source=ig_web_button_share_sheet&igsh=ZDNlZDc0MzIxNw==")
(def email-api-url "https://lpw-email-api.onrender.com/api/email")
(defonce app-state (r/atom {:page :home :theme (or (.getItem js/localStorage "lpw-theme") "light") :menu-open? false :gallery-index 0 :sent? false :sending? false :error? false}))
(def nav-items [[:home "Home"] [:pricing "Pricing"] [:gallery "Gallery"] [:safety "Safety & care"] [:connect "Let’s connect"]])
(defn icon [name] (let [paths {:sun "M12 3v2m0 14v2M3 12h2m14 0h2m-3.6-5.6-1.4 1.4M7 17l-1.4 1.4m0-12 1.4 1.4M17 17l1.4 1.4" :moon "M20 15.5A8.5 8.5 0 0 1 8.5 4 8.5 8.5 0 1 0 20 15.5Z" :instagram "M7 2h10a5 5 0 0 1 5 5v10a5 5 0 0 1-5 5H7a5 5 0 0 1-5-5V7a5 5 0 0 1 5-5Zm9.5 9.4a4.5 4.5 0 1 1-9 0 4.5 4.5 0 0 1 9 0ZM18 6.2h.01" :arrow "M5 12h14m-6-6 6 6-6 6" :up "M12 19V5m-6 6 6-6 6" :menu "M4 7h16M4 12h16M4 17h16" :shield "M12 3 20 6v5c0 5-3.4 8.5-8 10-4.6-1.5-8-5-8-10V6l8-3Z" :heart "M12 20S4 15 4 9.5A4.5 4.5 0 0 1 12 6a4.5 4.5 0 0 1 8 3.5C20 15 12 20 12 20Z"}] [:svg.icon {:viewBox "0 0 24 24" :aria-hidden true :fill (if (= name :heart) "currentColor" "none") :stroke "currentColor" :stroke-width "1.8" :stroke-linecap "round" :stroke-linejoin "round"} [:path {:d (get paths name)}]]))
(defn go! [page] (swap! app-state assoc :page page :menu-open? false) (.scrollTo js/window #js {:top 0 :behavior "smooth"}))
(defn brand [] [:button.brand {:on-click #(go! :home) :aria-label "Little Paint & Wonder home"} [:img {:src "/assets/brand-logo.png" :alt "Little Paint & Wonder" :width 180 :height 180}]])
(defn theme-toggle [] [:button.icon-button {:on-click #(let [next (if (= "light" (:theme @app-state)) "dark" "light")] (.setItem js/localStorage "lpw-theme" next) (swap! app-state assoc :theme next)) :aria-label "Toggle colour theme"} [icon (if (= "light" (:theme @app-state)) :moon :sun)]])
(defn header [] [:header.site-header [:div.wrap.header-inner [brand] [:nav.desktop-nav {:aria-label "Main navigation"} (for [[id label] nav-items] ^{:key (name id)} [:button {:class (when (= id (:page @app-state)) "active") :on-click #(go! id)} label])] [:div.header-actions [theme-toggle] [:a.instagram-link {:href instagram-url :target "_blank" :rel "noreferrer" :aria-label "Follow Little Paint & Wonder on Instagram"} [icon :instagram]] [:button.menu-button {:on-click #(swap! app-state update :menu-open? not) :aria-label "Open navigation"} [icon :menu]]] (when (:menu-open? @app-state) [:nav.mobile-nav {:aria-label "Mobile navigation"} (for [[id label] nav-items] ^{:key (name id)} [:button {:on-click #(go! id)} label])])]])
(defn hero [] [:section.hero [:div.wrap.hero-grid [:div.hero-copy [:p.eyebrow "A little bit of wonder"] [:h1 "Create, paint" [:br] "and " [:em "wonder."]] [:p.lead "Every Little Paint & Wonder creation starts as a blank canvas. Choose your colours, add your creativity, and make something completely your own."] [:div.hero-actions [:button.button.primary {:on-click #(go! :pricing)} "View pricing" [icon :arrow]] [:a.text-link {:href instagram-url :target "_blank" :rel "noreferrer"} "Follow our creations"]] [:div.trust-row [icon :heart] [:p [:strong "Made with love in Australia"] "Craft activities for little creators aged 3+."]]] [:div.hero-art {:aria-label "Little Paint & Wonder logo artwork"} [:img {:src "/assets/hero-logo-transparent.png" :alt "Little Paint & Wonder creative craft logo" :width 640 :height 640 :fetchpriority "high" :decoding "async"}] [:span.hero-sticker "Made in" [:br] "Australia"]]]])
(defn story [] [:section.intro.wrap [:p.eyebrow "A small creative studio"] [:h2 "A world for little hands and big imaginations."] [:p "We make keepsake craft activities that let children play with colour, discover their own ideas and create something they can be proud of. Every kit is prepared with love in Australia."] [:div.value-cards [:article [icon :heart] [:h3 "Choose your colours"] [:p "Bring your own palette, personality and point of view."]] [:article [icon :shield] [:h3 "Create with care"] [:p "Simple material and safety guidance is always close by."]] [:article [icon :sun] [:h3 "Coming soon"] [:p "Online ordering and e-commerce are on their way — watch this space."]]]])
(def plaster-packs [{:name "1 pack" :price "$5"} {:name "1 Pack (Kraft Paper Gift Box)" :price "$7.50"} {:name "1 Large Plaster Pack" :price "$10"} {:name "1 Large Party Bag" :price "$20"} {:name "1 Party Pack" :price "$70"}])
(def colour-paint-strips [{:name "1 strip" :price "$2.50"} {:name "3+ strips" :price "$2.00 each"}])
(def pearl-paint-strips [{:name "1 strip" :price "$3.00"} {:name "3 strips" :price "$7.50"}])
(def mini-brushes [{:name "6 brushes" :price "$1.00"}])
(def party-packs [{:name "10 packs" :price "$45"} {:name "15 packs" :price "$67.50"} {:name "25 packs" :price "$112.50"} {:name "40 packs" :price "$180"} {:name "50 packs" :price "$225"}])
(defn price-list [items] [:ul.price-list (for [{:keys [name price]} items] ^{:key (str name price)} [:li [:span name] [:strong price]])])
(defn price-card [title note items] [:article.price-card [:div.price-card-heading [:h3 title] (when note [:p note])] [price-list items]])
(defn pricing [] [:section.pricing-section {:id "pricing"} [:div.wrap [:div.section-heading.pricing-heading [:p.eyebrow "Paint, create & wonder"] [:h2 "Simple pricing for colourful fun."] [:p "Choose a little creative activity or stock up for parties, playdates and special events. Prices shown below are from our current product and party pack guide."]] [:div.pricing-feature-grid [price-card "Paint & Create Plaster Packs" "Handcrafted plaster creation · paintbrush · 6 vibrant paint pots, including pearl & glitter" plaster-packs] [price-card "Party Packs" "Perfect for birthdays, playdates, daycare & special events" party-packs]] [:div.pricing-grid [price-card "Colour Paint Strips" "6 paints" colour-paint-strips] [price-card "Pearl Paint Strips" "6 paints" pearl-paint-strips] [price-card "Mini Brushes" nil mini-brushes]] [:div.pricing-note [:span "✦"] [:p [:strong "Party packs ready to take home"] " While stock lasts · Pre-orders welcome."]]]])
(def gallery-items [{:src "/assets/premium-paint-your-own-kits.jpeg" :alt "Premium paint-your-own kits from Little Paint & Wonder" :title "Premium Paint-Your-Own Kits" :description "Three colourful paint-your-own craft sets: Bee & Honey Adventure, Wild West Cowboy Roundup and Fairy Tale Princess Magic."}
                    {:src "/assets/llama-set.jpeg" :alt "Llama paint-your-own set" :title "Llama Set" :description "A cosy llama-themed plaster pack with paints and a brush."}
                    {:src "/assets/dino-set.jpeg" :alt "Dino paint-your-own set" :title "Dino Set" :description "A playful dinosaur-themed plaster pack with paints and a brush."}
                    {:src "/assets/puzzle-set.jpeg" :alt "Puzzle paint-your-own set" :title "Puzzle Set" :description "A sweet puzzle-themed plaster pack ready to paint."}
                    {:src "/assets/unicorn-set.jpeg" :alt "Unicorn paint-your-own set" :title "Unicorn Set" :description "A magical unicorn-themed plaster pack with paints and a brush."}            
                    {:src "/assets/mermaid-tale.jpeg" :alt "Mermaid tale plaster pieces" :title "Mermaid Tale" :description "Cake size mermaid tale."}
                    {:src "/assets/image0.jpeg" :alt "0" :title "" :description ""}
                    {:src "/assets/image1.jpeg" :alt "1" :title "" :description ""}
                    {:src "/assets/image2.jpeg" :alt "2" :title "" :description ""}
                    {:src "/assets/image3.jpeg" :alt "3" :title "" :description ""}
                    {:src "/assets/image4.jpeg" :alt "4" :title "" :description ""}
                    {:src "/assets/61a28710-1f31-476c-b7c7-7759748f3e01.jpeg" :alt "5" :title "" :description ""}
                    {:src "/assets/ba9965ed-d12b-4e09-a7cd-de68bf32cb0a.jpeg" :alt "6" :title "" :description ""}
                    ])
(defn change-gallery! [amount] (swap! app-state update :gallery-index #(mod (+ % amount) (count gallery-items))))
(defn gallery []
  (r/with-let [timer (js/setInterval #(change-gallery! 1) 5000)]
    (let [index (:gallery-index @app-state)
          {:keys [src alt title description]} (nth gallery-items index)]
      [:section.gallery-section {:id "gallery"}
       [:div.wrap
        [:div.section-heading.gallery-heading
         [:p.eyebrow "Gallery"]
         [:h2 "A peek at what’s inside."]
         [:p "Explore our paint-your-own kits and the colourful little creations they inspire."]]
        [:div.gallery-carousel {:aria-roledescription "carousel" :aria-label "Little Paint & Wonder gallery"}
         [:figure.gallery-card
          [:img {:src src :alt alt :width 896 :height 1196 :loading "lazy" :decoding "async"}]
          [:figcaption [:h3 title] [:p description]]]
         [:div.gallery-controls
          [:button.gallery-button {:type "button" :on-click #(change-gallery! -1) :aria-label "Show previous gallery image"} "← Previous"]
          [:p.gallery-status {:aria-live "polite"} (str (inc index) " of " (count gallery-items))]
          [:button.gallery-button {:type "button" :on-click #(change-gallery! 1) :aria-label "Show next gallery image"} "Next →"]]]]])
  (finally (js/clearInterval timer))))
(def paints [{:title "Washable poster paint" :note "Materials" :copy "Water-based, washable poster paint for artful afternoons."} {:title "Quality casting plaster" :note "Materials" :copy "Used to make decorative plaster creations that dry into special keepsakes."}])
(def safety-points ["Recommended for ages 3+ with adult supervision." "This is a craft activity — not intended as a toy." "Do not eat or place plaster or paint in the mouth." "Small pieces may present a choking hazard." "Plaster may break if dropped — handle with care." "Use paint as directed and keep away from eyes and mouth." "Allow your creation to dry completely before handling or displaying." "Please retain this information for future reference."])
(defn safety [] [:section.content-section.safety {:id "safety"} [:div.wrap [:div.section-heading [:p.eyebrow "Safety & care"] [:h2 "The grown-up corner"] [:p "A few simple notes help all the creative fun stay happy, safe and easy. Materials, paint and plaster guidance are all gathered here for future reference."]] [:div.materials-grid [:article.material-card [:div.material-icon "✦"] [:p.label "Materials"] [:h3 "What’s inside"] [:ul (for [{:keys [title note copy]} paints] ^{:key title} [:li [:strong title] [:span note] [:p copy]])]] [:article.safety-card [:div.card-icon [icon :shield]] [:h3 "Safety & care"] [:ul (for [point safety-points] ^{:key point} [:li point])]]] [:div.first-aid [:article [icon :heart] [:h3 "Painting care"] [:p "Wash hands after painting. Protect clothing and surfaces from paint, and keep containers closed when not in use."]] [:article [icon :shield] [:h3 "If paint gets in eyes"] [:p "Rinse thoroughly with clean water. If irritation continues or you are concerned, seek medical advice."]] [:article [icon :sun] [:h3 "Plaster dust"] [:p "Do not dry-sand plaster around children. Any sanding, cutting or finishing should be done by an adult."]]]]])
(defn connect [] [:section.connect {:id "connect"} [:div.wrap.connect-grid [:div [:p.eyebrow "Let’s connect"] [:h2 "New creations, ideas and inspiration."] [:p "Follow along on Instagram for colourful little makes and updates as our online shop comes to life."] [:a.button.primary {:href instagram-url :target "_blank" :rel "noreferrer"} [icon :instagram] " @littlepaintandwonder"] [:p.coming "Online ordering is coming soon."]] [:a.qr-card {:href instagram-url :target "_blank" :rel "noreferrer" :aria-label "Open Little Paint and Wonder on Instagram"} [:img {:src "/assets/instagram-qr.png" :alt "QR code for Little Paint and Wonder Instagram" :width 400 :height 400 :loading "lazy" :decoding "async"}] [:span "Scan to follow"]]]])
(defn clear-contact-form! [form]
  (doseq [field (.querySelectorAll form "input, textarea")]
    (set! (.-value field) ""))
  (swap! app-state assoc :sent? false :sending? false :error? false))
(defn submit-contact! [form]
  (let [data (js/FormData. form)
        payload (clj->js {:name (.get data "name") :email (.get data "email") :enquiry (.get data "message")})]
    (swap! app-state assoc :sent? true :sending? false :error? false)
    (js/setTimeout #(clear-contact-form! form) 2500)
    (-> (js/fetch email-api-url #js {:method "POST" :headers #js {"Content-Type" "application/json"} :body (js/JSON.stringify payload)})
        (.catch (fn [_] nil)))))
(defn contact [] [:section.contact [:div.wrap.contact-grid [:div [:p.eyebrow "Contact us"] [:h2 "Have a question or an idea?"] [:p "We would love to hear from you — whether you are asking about a kit, a bulk order, or simply want to say hello."] [:p.contact-note "Online ordering is coming soon. For now, send us an enquiry and we’ll be in touch."]] [:form.contact-form {:on-submit (fn [e] (.preventDefault e) (submit-contact! (.-currentTarget e)))} [:label {:for "contact-name"} "Name"] [:input {:id "contact-name" :name "name" :required true :autocomplete "name"}] [:label {:for "contact-email"} "Email"] [:input {:id "contact-email" :name "email" :type "email" :required true :autocomplete "email"}] [:label {:for "contact-message"} "How can we help?"] [:textarea {:id "contact-message" :name "message" :required true :rows 4}] [:button.button.primary {:type "submit" :disabled (:sent? @app-state)} (if (:sent? @app-state) "Enquiry sent" "Send enquiry") [icon :arrow]]]]])
(defn footer [] [:footer.site-footer [:div.wrap.footer-inner [brand] [:p "Little Paint & Wonder · Made with love in Australia"] [:a.footer-insta {:href instagram-url :target "_blank" :rel "noreferrer"} [icon :instagram] " Instagram"] [:button.back-top {:on-click #(.scrollTo js/window #js {:top 0 :behavior "smooth"})} [icon :up] " Back to top"]]])
(defn page-content [] (case (:page @app-state) :home [:<> [hero] [story] [pricing] [gallery] [safety] [connect] [contact]] :pricing [:<> [pricing] [gallery] [contact]] :gallery [:<> [gallery] [pricing] [contact]] :safety [:<> [safety] [connect] [contact]] :connect [:<> [connect] [contact]]))
(defn app [] [:main {:class (str "app theme-" (:theme @app-state))} [header] [page-content] [footer] [:button.floating-top {:on-click #(.scrollTo js/window #js {:top 0 :behavior "smooth"}) :aria-label "Back to top"} [icon :up]]])
(defn init [] (let [root (rdom/create-root (.getElementById js/document "app"))] (rdom/render root [app])))
