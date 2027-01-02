import sys,pathlib
name=sys.argv[1]; p=pathlib.Path("compiler/call_native.cpp"); s=p.read_text()
M={"none":None,
"sticky-status":('else out<<"  je .Lores_scalar_entry_ok\\n  movq %r9, %rdx\\n.Lores_scalar_entry_ok:\\n";',
 'else out<<"  je .Lores_scalar_entry_ok\\n  movq %r9, %rdx\\n.Lores_scalar_entry_ok:\\n";\n    out<<"  orq %rdx, lores_sticky(%rip)\\n  movq lores_sticky(%rip), %rdx\\n.lcomm lores_sticky,8\\n";'),
"comment-gap":("if (after>=text_.size() || !space(text_[after]))","if (after>=text_.size() || (!space(text_[after]) && text_.substr(after,2)!=\"/*\"))"),
"double-bang":('const auto suffix=word=="copy" && text_.substr(at_,2)=="!!" ? 2u : 1u;','const auto suffix=(word=="copy" || word=="trap") && text_.substr(at_,2)=="!!" ? 2u : 1u;'),
"large-by-minus-one":('<<"  cmpq %r10, %rax\\n  je "<<effect_target<<"\\n"\n         <<".Lores_div_safe_"','<<"  movq %rax, %r10\\n  addq %rax, %r10\\n  jo "<<effect_target<<"\\n"\n         <<".Lores_div_safe_"')}
e=M[name]
if e:
    assert s.count(e[0])==1,(name,s.count(e[0])); p.write_text(s.replace(*e))
