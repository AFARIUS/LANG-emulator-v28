grammar ConfigLang;

program: statement* EOF;

statement
    : assignment
    | dict
    ;

assignment: value ARROW ID SEMI?;

dict: LBRACE (pair (SEMI pair)* SEMI?)? RBRACE;
pair: ID COLON value;

value
    : eval      # EvalValue
    | dict      # DictValue
    | STRING    # StringValue
    | NUMBER    # NumberValue
    ;

eval: HASH LBRACKET ID RBRACKET;

ARROW: '->';
HASH: '#';
LBRACE: '{';
RBRACE: '}';
LBRACKET: '[';
RBRACKET: ']';
COLON: ':';
SEMI: ';';

ID: [a-z][a-z0-9_]*;
STRING: '\'' ~['\r\n]* '\'';
NUMBER: '-'? ( [0-9]+ | [0-9]+ '.' [0-9]+ | '.' [0-9]+ ) ( [eE] [-+]? [0-9]+ )?;

WS: [ \t\r\n]+ -> skip;