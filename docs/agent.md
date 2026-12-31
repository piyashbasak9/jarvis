# Agent notes

The agent uses Spring AI's OpenAI chat model with backend registered tools. Finance tools get the user ID from the authenticated security context. The current tool set covers account listing, income, expenses, and transfers. Tool calls save transactions through the same service used by the REST API.

The system prompt is in `backend/src/main/resources/prompts/system-prompt.st`. The assistant must rely on tool results for finance amounts and summaries. Set `OPENAI_API_KEY` and `OPENAI_MODEL` for live chat.
