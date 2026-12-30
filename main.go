package main

import (
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"net/url"
	"os"
	"time"
)

var version = "dev"

type update struct {
	UpdateID int `json:"update_id"`
	Message  *struct {
		Text string `json:"text"`
		Chat struct {
			ID int64 `json:"id"`
		} `json:"chat"`
	} `json:"message"`
}

func main() {
	token := os.Getenv("TELE_TOKEN")
	if token == "" {
		log.Fatal("TELE_TOKEN is not set")
	}
	api := "https://api.telegram.org/bot" + token
	log.Println("kbot started, version", version)
	offset := 0
	for {
		resp, err := http.Get(fmt.Sprintf("%s/getUpdates?timeout=30&offset=%d", api, offset))
		if err != nil {
			log.Println(err)
			time.Sleep(3 * time.Second)
			continue
		}
		var r struct {
			Result []update `json:"result"`
		}
		json.NewDecoder(resp.Body).Decode(&r)
		resp.Body.Close()
		for _, u := range r.Result {
			offset = u.UpdateID + 1
			if u.Message == nil {
				continue
			}
			text := "Hello I'm Kbot " + version
			if u.Message.Text != "/start" && u.Message.Text != "hello" {
				text = "You said: " + u.Message.Text
			}
			http.PostForm(api+"/sendMessage", url.Values{"chat_id": {fmt.Sprint(u.Message.Chat.ID)}, "text": {text}})
		}
	}
}
